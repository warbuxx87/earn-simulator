package simulator.util;

import java.util.Comparator;
import java.util.Map;

public class CollectionsUtil {

    public static Comparator<Map<String, String>> timestampComparator = (Map<String, String> m1, Map<String, String> m2)
            -> m1.get("timestamp").compareTo(m2.get("timestamp"));
}
