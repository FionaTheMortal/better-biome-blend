package fionathemortal.betterbiomeblend.common.cache;

import java.util.ArrayList;
import java.util.concurrent.locks.ReentrantLock;

public final class LocalCacheList
{
    private final ReentrantLock         lock   = new ReentrantLock();
    private final ArrayList<LocalCache> caches = new ArrayList<>();

    public LocalCache
    newLocalCache()
    {
        LocalCache result = new LocalCache(Thread.currentThread());

        lock.lock();

        caches.add(result);

        lock.unlock();

        return result;
    }

    void
    lockedReleaseDeadThreadSlices(SliceCache sliceCache)
    {
        lock.lock();

        int index = 0;

        while (index < caches.size())
        {
            LocalCache localCache = caches.get(index);

            if (localCache.owner.isAlive())
            {
                ++index;
            }
            else
            {
                sliceCache.lockedReleaseLocalSlices(localCache);

                caches.remove(index);
            }
        }

        lock.unlock();
    }
}
