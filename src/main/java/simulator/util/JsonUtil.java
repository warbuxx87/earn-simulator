package simulator.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;

public class JsonUtil {

    final static ObjectMapper mapper = new ObjectMapper();

    private static List<Map<String, String>> convertToMap(String response) throws JsonProcessingException {
        List<Map<String, String>> map
                = mapper.readValue(response, new TypeReference<List<Map<String, String>>>() {
                });
        return map;
    }

}
