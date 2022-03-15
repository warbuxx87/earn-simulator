package simulator.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import static simulator.conf.Constants.ALKEMI_API_ACCOUNTS_URL;
import static simulator.conf.Constants.ALKEMI_API_HISTORY_URL;
import static simulator.conf.Constants.ALKEMI_API_MARKETS_URL;
import static simulator.util.CollectionsUtil.timestampComparator;
import static simulator.util.NetworkingUtil.getStringFromUrl;

public class EarnApiService {

    final static ObjectMapper mapper = new ObjectMapper();

    public List<Map<String, JsonNode>> getAccounts() throws Exception {
        final String alkAccountsString = getStringFromUrl(ALKEMI_API_ACCOUNTS_URL);
        JsonNode json = mapper.readTree(alkAccountsString);
        List<Map<String, JsonNode>> map
                = mapper.readValue(json.toString(), new TypeReference<List<Map<String, JsonNode>>>() {
                }
                );
        return map;
    }

    public List<Map<String, JsonNode>> getPoolSizes() throws Exception {
        final String alkMarketsString = getStringFromUrl(ALKEMI_API_MARKETS_URL);
        JsonNode json = mapper.readTree(alkMarketsString);
        List<Map<String, JsonNode>> map
                = mapper.readValue(json.toString(), new TypeReference<List<Map<String, JsonNode>>>() {
                }
                );
        return map;
    }

    public List<Map<String, String>> getALKTrades() throws Exception {
        final String alkTradeString = getStringFromUrl(ALKEMI_API_HISTORY_URL);
        JsonNode json = mapper.readTree(alkTradeString);
        List<Map<String, String>> map
                = mapper.readValue(json.toString(), new TypeReference<List<Map<String, String>>>() {
                }
                );
        Collections.sort(map, timestampComparator); // sort TXs by date
        return map;
    }

}
