/*
 * Copyright (c) 2010-2026 Contributors to the openHAB project
 *
 * See the NOTICE file(s) distributed with this work for additional
 * information.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0
 *
 * SPDX-License-Identifier: EPL-2.0
 */
package org.openhab.binding.pbx3cx.internal;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;
import org.openhab.binding.pbx3cx.internal.dto.CallerInfo;

/**
 * Which number is the caller on an inbound trunk call (2026-12-20).
 * <p>
 * 2026-12-15 09:53:02 (numbers replaced by placeholders): ActiveCalls said
 * {@code 10001 GOIP GSM (+4512345678)} - the right caller - but the binding asked CallHistoryView for the newest
 * segment on trunk 10001, which was still the PREVIOUS call, and showed +4587654321 (same on 2026-12-10 11:27).
 * On the 1TEL trunk ActiveCalls also carries the real caller in the parentheses
 * ({@code 1TEL.DK Trunk (23456789)}). The history is only a fallback for a trunk string with no number in it.
 *
 * @author Nanna Agesen - Initial contribution
 */
@NonNullByDefault
class Pbx3cxCallerNumberTest {

    @Test
    void theNumberActiveCallsGivesWinsAndTheHistoryIsNotAsked() {
        AtomicInteger asked = new AtomicInteger();
        CallerInfo gsm = CallerInfo.parse("10001 GOIP GSM (+4512345678)");
        String n = Pbx3cxServerHandler.trunkCallerNumber(gsm, () -> {
            asked.incrementAndGet();
            return "+4587654321";   // the previous call on this trunk
        });
        assertEquals("+4512345678", n);
        assertEquals(0, asked.get(), "CallHistoryView must not be asked when ActiveCalls has the number");

        CallerInfo tel = CallerInfo.parse("10002 1TEL.DK Trunk (23456789)");
        assertEquals("23456789", Pbx3cxServerHandler.trunkCallerNumber(tel, () -> "99999999"));
    }

    @Test
    void noNumberInTheTrunkStringFallsBackToTheHistoryThenToTheTrunk() {
        CallerInfo bare = CallerInfo.parse("10002 1TEL.DK Trunk");
        assertEquals("34567890", Pbx3cxServerHandler.trunkCallerNumber(bare, () -> "34567890"));
        assertEquals("10002", Pbx3cxServerHandler.trunkCallerNumber(bare, () -> null));
    }
}
