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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.eclipse.jdt.annotation.NonNullByDefault;
import org.junit.jupiter.api.Test;
import org.openhab.core.library.types.StringType;
import org.openhab.core.thing.Bridge;
import org.openhab.core.thing.ChannelUID;
import org.openhab.core.thing.ThingStatus;
import org.openhab.core.thing.ThingUID;
import org.openhab.core.thing.binding.ThingHandlerCallback;
import org.openhab.core.types.RefreshType;

/**
 * "PBX Status" stood on ERROR after the restart of 2026-12-17 although the thing was ONLINE from 16:05:46:
 * the status was sent once, at connect, before the item was there to take it (mapdb then restored the
 * old ERROR). A REFRESH - what openHAB sends when a channel is linked - must answer with the status.
 *
 * @author Nanna Agesen - Initial contribution
 */
@NonNullByDefault
class Pbx3cxSystemStatusTest {

    private static final ThingUID UID = new ThingUID(Pbx3cxBindingConstants.THING_TYPE_SERVER, "pbx");
    private static final ChannelUID STATUS = new ChannelUID(UID, Pbx3cxBindingConstants.CHANNEL_SYSTEM_STATUS);

    private ThingHandlerCallback handlerWith(ThingStatus status) {
        Bridge bridge = mock(Bridge.class);
        when(bridge.getUID()).thenReturn(UID);
        when(bridge.getStatus()).thenReturn(status);
        Pbx3cxServerHandler handler = new Pbx3cxServerHandler(bridge);
        ThingHandlerCallback cb = mock(ThingHandlerCallback.class);
        handler.setCallback(cb);
        handler.handleCommand(STATUS, RefreshType.REFRESH);
        return cb;
    }

    @Test
    void refreshOnAnOnlineThingAnswersOnline() {
        verify(handlerWith(ThingStatus.ONLINE)).stateUpdated(eq(STATUS), eq(new StringType("ONLINE")));
    }

    @Test
    void refreshOnAnOfflineThingAnswersError() {
        verify(handlerWith(ThingStatus.OFFLINE)).stateUpdated(eq(STATUS), eq(new StringType("ERROR")));
    }

    @Test
    void refreshWhileStillInitializingSaysNothing() {
        verify(handlerWith(ThingStatus.INITIALIZING), never()).stateUpdated(any(), any());
    }
}
