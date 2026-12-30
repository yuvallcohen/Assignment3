package acptTests;

import java.util.HashMap;
import java.util.Map;

import acptTests.auxiliary.DBData;
import bridgeProject.BridgeProject;
import bridgeProject.BridgeProxy;
import bridgeProject.RealBridgeProject;

public abstract class Driver {

    public static BridgeProject getBridge() {

        Map<String, String> studentIds = new HashMap<>();

        for (int i = 0; i < DBData.studentIDs.length
                && i < DBData.students.length; i++) {

            studentIds.put(DBData.students[i][0],
                    DBData.studentIDs[i]);
        }

        BridgeProxy bridge = new BridgeProxy();

        bridge.setRealBridge(
                new RealBridgeProject(studentIds, true));

        return bridge;
    }
}