import java.util.*;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.zip.CRC32;

public class Main {

    public static class Message {
        private final String id;
        private final String key;
        private final String payload;
        private long offset;

        public Message(String id, String key, String payload) {
            this.id = id;
            this.key = key;
            this.payload = payload;
        }

        public String getId() { return id; }
        public String getKey() { return key; }
        public String getPayload() { return payload; }
        public long getOffset() { return offset; }
        public void setOffset(long offset) { this.offset = offset; }
    }

    public static class Partition {
        private final int id;
        private final List<Message> messages = new ArrayList<>();
        private long offset = 0;
        private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

        public Partition(int id) {
            this.id = id;
        }

        public int getId() { return id; }

        public long append(Message msg) {
            rwLock.writeLock().lock();
            try {
                msg.setOffset(offset);
                offset++;
                messages.add(msg);
                return msg.getOffset();
            } finally {
                rwLock.writeLock().unlock();
            }
        }

        public List<Message> read(long offset) {
            rwLock.readLock().lock();
            try {
                if (offset >= messages.size()) {
                    return Collections.emptyList();
                }
                List<Message> result = new ArrayList<>();
                for (int i = (int) offset; i < messages.size(); i++) {
                    result.add(messages.get(i));
                }
                return result;
            } finally {
                rwLock.readLock().unlock();
            }
        }
    }

    public interface Partitioner {
        int getPartition(String key, int totalPartitions);
    }

    public static class HashPartitioner implements Partitioner {
        @Override
        public int getPartition(String key, int totalPartitions) {
            CRC32 crc = new CRC32();
            crc.update(key.getBytes());
            long hash = crc.getValue();
            return (int) (hash % totalPartitions);
        }
    }

    public static class Topic {
        private final String name;
        private final List<Partition> partitions = new ArrayList<>();
        private final Partitioner partitioner;

        public Topic(String name, int partitionCount) {
            this.name = name;
            this.partitioner = new HashPartitioner();
            for (int i = 0; i < partitionCount; i++) {
                partitions.add(new Partition(i));
            }
        }

        public String getName() { return name; }
        public List<Partition> getPartitions() { return partitions; }

        public void publish(String key, String payload) {
            int pid = partitioner.getPartition(key, partitions.size());
            Message msg = new Message(String.format("%s-%s", key, payload), key, payload);
            long offset = partitions.get(pid).append(msg);
            System.out.printf("[Producer] Key=%s stored in Partition=%d Offset=%d\n", key, pid, offset);
        }
    }

    public static class OffsetManager {
        private final Map<String, Long> offsets = new HashMap<>();
        private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

        public long get(String consumer) {
            rwLock.readLock().lock();
            try {
                return offsets.getOrDefault(consumer, 0L);
            } finally {
                rwLock.readLock().unlock();
            }
        }

        public void commit(String consumer, long offset) {
            rwLock.writeLock().lock();
            try {
                offsets.put(consumer, offset);
            } finally {
                rwLock.writeLock().unlock();
            }
        }
    }

    public static class Consumer {
        private final String id;
        private final Topic topic;
        private final OffsetManager offsets;

        public Consumer(String id, Topic topic, OffsetManager offsets) {
            this.id = id;
            this.topic = topic;
            this.offsets = offsets;
        }

        public void poll(int partitionID) {
            String key = String.format("%s-%d", id, partitionID);
            long offset = offsets.get(key);
            List<Message> msgs = topic.getPartitions().get(partitionID).read(offset);

            if (msgs.isEmpty()) {
                System.out.printf("[Consumer %s] No Messages\n", id);
                return;
            }

            for (Message msg : msgs) {
                System.out.printf("[Consumer %s] Partition=%d Offset=%d Payload=%s\n",
                        id, partitionID, msg.getOffset(), msg.getPayload());
                offsets.commit(key, msg.getOffset() + 1);
            }
        }
    }

    public static class Broker {
        private final Map<String, Topic> topics = new HashMap<>();
        private final ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();

        public void createTopic(String name, int partitions) {
            rwLock.writeLock().lock();
            try {
                topics.put(name, new Topic(name, partitions));
                System.out.printf("[Broker] Topic %s created with %d partitions\n", name, partitions);
            } finally {
                rwLock.writeLock().unlock();
            }
        }

        public void publish(String topicName, String key, String payload) {
            rwLock.readLock().lock();
            try {
                Topic t = topics.get(topicName);
                if (t == null) {
                    System.out.println("topic not found");
                    return;
                }
                t.publish(key, payload);
            } finally {
                rwLock.readLock().unlock();
            }
        }

        public Topic getTopic(String name) {
            rwLock.readLock().lock();
            try {
                return topics.get(name);
            } finally {
                rwLock.readLock().unlock();
            }
        }
    }

    public static void main(String[] args) {
        Broker broker = new Broker();
        broker.createTopic("orders", 4);

        // Producer
        broker.publish("orders", "order-123", "created");
        broker.publish("orders", "order-123", "payment-complete");
        broker.publish("orders", "order-123", "shipped");
        broker.publish("orders", "order-456", "created");
        broker.publish("orders", "order-456", "payment-complete");

        // Consumer
        OffsetManager offsetManager = new OffsetManager();
        Consumer consumer1 = new Consumer("C1", broker.getTopic("orders"), offsetManager);

        System.out.println("\n--- Reading Partition 0 ---");
        consumer1.poll(0);

        System.out.println("\n--- Reading Partition 1 ---");
        consumer1.poll(1);

        System.out.println("\n--- Reading Partition 2 ---");
        consumer1.poll(2);

        System.out.println("\n--- Reading Partition 3 ---");
        consumer1.poll(3);
    }
}
