package dev.crossvas.lookingatplugin.utils;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import ic2.api.energy.EnergyNet;
import ic2.api.energy.PacketStats;
import ic2.api.energy.TransferStats;
import ic2.api.energy.tile.IEnergyTile;
import ic2.core.utils.collection.LongAverager;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Straight copy-paste of {@link ic2.probeplugin.info.transport.CableProvider.EnergyContainer}
 * © IC2Classic Dev
 */


public class EnergyContainer {

    static final Cache<CacheKey, EnergyContainer> CACHE = CacheBuilder.newBuilder()
            .expireAfterAccess(1L, TimeUnit.SECONDS)
            .maximumSize(128L)
            .build();

    private final LongAverager energyIn = new LongAverager(5);
    private final LongAverager energyOut = new LongAverager(5);
    private final LongAverager packetsIn = new LongAverager(5);
    private final LongAverager packetsOut = new LongAverager(5);

    private boolean initialized;
    private long lastTime;
    private long lastIn;
    private long lastOut;
    private long lastPacketsIn;
    private long lastPacketsOut;

    public static EnergyContainer getContainer(IEnergyTile tile) {
        CacheKey key = new CacheKey(tile.getWorldObj().dimension(), tile.getPosition().asLong());
        EnergyContainer result = CACHE.asMap().computeIfAbsent(key, ignored -> new EnergyContainer());

        result.tick(
                tile.getWorldObj().getGameTime(),
                EnergyNet.INSTANCE.getStats(tile),
                EnergyNet.INSTANCE.getPacketStats(tile)
        );

        return result;
    }

    public void tick(long time, TransferStats stat, List<PacketStats> stats) {
        long currentIn = stat.getEnergyIn();
        long currentOut = stat.getEnergyOut();
        long currentPacketsIn = countPackets(stats, false);
        long currentPacketsOut = countPackets(stats, true);

        if (!initialized || time < lastTime) {
            resetBaseline(time, currentIn, currentOut, currentPacketsIn, currentPacketsOut);
            return;
        }

        long diff = time - lastTime;
        if (diff == 0L) return;

        // EnergyNet statistics may reset; avoid adding negative rates to the averages.
        if (currentIn < lastIn || currentOut < lastOut ||
                currentPacketsIn < lastPacketsIn || currentPacketsOut < lastPacketsOut) {
            resetBaseline(time, currentIn, currentOut, currentPacketsIn, currentPacketsOut);
            return;
        }

        energyIn.addEntry((currentIn - lastIn) / diff);
        energyOut.addEntry((currentOut - lastOut) / diff);
        packetsIn.addEntry((currentPacketsIn - lastPacketsIn) / diff);
        packetsOut.addEntry((currentPacketsOut - lastPacketsOut) / diff);

        resetBaseline(time, currentIn, currentOut, currentPacketsIn, currentPacketsOut);
    }

    private void resetBaseline(long time, long in, long out, long packetsIn, long packetsOut) {
        initialized = true;
        lastTime = time;
        lastIn = in;
        lastOut = out;
        lastPacketsIn = packetsIn;
        lastPacketsOut = packetsOut;
    }

    private static long countPackets(List<PacketStats> stats, boolean in) {
        long result = 0L;

        for (PacketStats stat : stats) {
            if (stat.isAccepting() != in) {
                result += stat.getPackets();
            }
        }

        return result;
    }

    public int getPacketsIn() {
        return (int) packetsIn.getAverage();
    }

    public int getPacketsOut() {
        return (int) packetsOut.getAverage();
    }

    public int getAverageIn() {
        return (int) energyIn.getAverage();
    }

    public int getAverageOut() {
        return (int) energyOut.getAverage();
    }
}

