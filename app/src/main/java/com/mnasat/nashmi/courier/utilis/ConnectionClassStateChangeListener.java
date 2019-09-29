package com.mnasat.nashmi.courier.utilis;

import com.facebook.network.connectionclass.ConnectionQuality;

public interface ConnectionClassStateChangeListener {
    public void onBandwidthStateChange(ConnectionQuality bandwidthState);
}
