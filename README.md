# LFU cache in Java

A least frequently used cache evicts the key with the lowest access count. When keys tie, it evicts the least recently used among them. A new key starts at frequency one. A successful get or an update to an existing key increments its frequency. A missed get returns an empty OptionalInt and leaves the cache unchanged. A zero-capacity cache stores nothing.

One hash map finds entries by key. A second groups keys by frequency, using a LinkedHashSet in each bucket to preserve insertion order. Promoting a key appends it to the next bucket, making it the most recently accessed key at that frequency. Tracking the minimum frequency gives direct access to the eviction bucket.

## Example

With capacity two, insert keys 1 and 2, then read key 1. Inserting key 3 evicts key 2 because its count is lower. Now read key 3. Keys 1 and 3 both have count two, but key 1 was accessed earlier. Inserting key 4 therefore evicts key 1.

## Big O complexity

Both get and put take **O(1) expected amortized time**, including promotion and eviction. Neither operation scans the cache. For capacity C, there are at most C entries and C nonempty frequency buckets, using **O(C + 1) logical storage**.

## Run

```sh
javac LfuCache.java
java LfuCache
```

Expected output

```text
false
false
40
```
