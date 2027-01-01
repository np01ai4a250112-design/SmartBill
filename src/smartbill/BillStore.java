package smartbill;

import java.util.LinkedList;
import java.util.Comparator;
import java.util.Locale;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.io.IOException;
import java.nio.file.*;
import java.util.Base64;
import java.nio.charset.StandardCharsets;

/** The linked list owns records; arrays are temporary algorithm snapshots. */
public class BillStore {
    private final LinkedList<Bill> bills = new LinkedList<>();
    private final LinkedList<String> recent = new LinkedList<>();
    public Bill[] all() { return bills.toArray(new Bill[0]); }
    public Bill find(String id) {
        for (Bill b : bills) if (b.id.equalsIgnoreCase(id)) return b;
        return null;
    }
    public void add(Bill b) {
        if (find(b.id) != null) throw new IllegalArgumentException("Bill ID already exists.");
        bills.add(b); recent.addLast(b.id);
        if (recent.size() > 5) recent.removeFirst();
    }
    public void update(String id, Bill replacement) {
        Bill old = find(id);
        if (old == null) throw new IllegalArgumentException("Select an existing bill.");
        if (!old.id.equals(replacement.id)) throw new IllegalArgumentException("Bill ID cannot be changed.");
        java.util.ListIterator<Bill> it = bills.listIterator();
        while (it.hasNext()) if (it.next() == old) { it.set(replacement); return; }
    }
    public void delete(String id) {
        Bill b = find(id);
        if (b == null) throw new IllegalArgumentException("Bill not found.");
        bills.remove(b); recent.remove(b.id);
    }
    public String recentText() { return recent.isEmpty() ? "No recent records" : String.join(", ", recent); }
    public BigDecimal total(boolean unpaidOnly) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Bill b : bills) if (!unpaidOnly || !b.paid) sum = sum.add(b.amount());
        return sum;
    }
    public BigDecimal periodTotal(LocalDate start, LocalDate end) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Bill b : bills) if (!b.date.isBefore(start) && !b.date.isAfter(end)) sum = sum.add(b.amount());
        return sum;
    }
    public int size() { return bills.size(); }
    public static Bill[] sort(Bill[] original, Comparator<Bill> cmp) {
        Bill[] a = original.clone();
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - i - 1; j++) {
                if (cmp.compare(a[j], a[j+1]) > 0) {
                    Bill tmp = a[j]; a[j] = a[j+1]; a[j+1] = tmp; swapped = true;
                }
            }
            if (!swapped) break;
        }
        return a;
    }
    public Bill binarySearch(String id) {
        Bill[] a = sort(all(), Comparator.comparing(b -> b.id));
        int low = 0, high = a.length - 1;
        String key = id.trim().toUpperCase(Locale.ROOT);
        while (low <= high) {
            int mid = low + (high-low)/2;
            int cmp = a[mid].id.compareTo(key);
            if (cmp == 0) return a[mid];
            if (cmp < 0) low = mid+1; else high = mid-1;
        }
        return null;
    }
    public Bill[] linearSearch(String value) {
        String key = value.trim().toLowerCase(Locale.ROOT);
        LinkedList<Bill> results = new LinkedList<>();
        for (Bill b : bills) {
            if (b.id.toLowerCase(Locale.ROOT).contains(key) ||
                b.customer.toLowerCase(Locale.ROOT).contains(key) ||
                b.date.toString().contains(key)) results.add(b);
        }
        return results.toArray(new Bill[0]);
    }
    public void seed() {
        String[] names = {"Anil Sharma","Rita Thapa","Suman Rai","Nisha KC","Bikash Joshi"};
        LocalDate now = LocalDate.now();
        for (int i=0;i<names.length;i++) {
            add(new Bill("B00"+(i+1), names[i], now.minusDays(i), 1000+i*200,
                    1120+i*220, new BigDecimal("10.00"), i%2==0));
        }
    }
    // Tab-separated records; names encoded to avoid broken delimiters.
    public void save(Path path) throws IOException {
        StringBuilder data = new StringBuilder();
        for (Bill b : bills) {
            String name = Base64.getEncoder().encodeToString(b.customer.getBytes(StandardCharsets.UTF_8));
            data.append(String.join("\t", b.id, name, b.date.toString(), ""+b.previous,
                    ""+b.current, b.rate.toPlainString(), ""+b.paid)).append("\n");
        }
        Path target = path.toAbsolutePath();
        Path tmp = Files.createTempFile(target.getParent(), "smartbill-", ".tmp");
        try {
            Files.writeString(tmp, data.toString());
            try { Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (AtomicMoveNotSupportedException e) { Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(tmp); }
    }
    public void load(Path path) throws IOException {
        BillStore loaded = new BillStore();
        try {
            for (String line : Files.readAllLines(path)) {
                if (line.isBlank()) continue;
                String[] p = line.split("\t", -1);
                if (p.length != 7 || !(p[6].equals("true") || p[6].equals("false")))
                    throw new IllegalArgumentException("Invalid file row");
                loaded.add(new Bill(p[0], new String(Base64.getDecoder().decode(p[1]), StandardCharsets.UTF_8),
                    LocalDate.parse(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]),
                    new BigDecimal(p[5]), Boolean.parseBoolean(p[6])));
            }
        } catch (RuntimeException e) { throw new IOException("Bill file contains an invalid record.", e); }
        bills.clear(); bills.addAll(loaded.bills); recent.clear(); recent.addAll(loaded.recent);
    }
}
