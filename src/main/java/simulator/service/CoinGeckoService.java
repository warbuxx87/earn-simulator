package simulator.service;

import com.litesoftwares.coingecko.CoinGeckoApiClient;
import com.litesoftwares.coingecko.constant.Currency;
import com.litesoftwares.coingecko.impl.CoinGeckoApiClientImpl;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import static simulator.conf.Constants.ALK_COIN_NAME;
import static simulator.conf.Constants.supportedCoinNames;

public class CoinGeckoService {

    Map<String, BigDecimal> coinPrices = new HashMap<>();

    public Map<String, BigDecimal> getSupportedPrices() {
        CoinGeckoApiClient coinGeckoClient = new CoinGeckoApiClientImpl();
        try {
            for (String coin : supportedCoinNames.keySet()) {
                double coinPrice = coinGeckoClient.getPrice(coin, Currency.USD).get(coin).get(Currency.USD);
                coinPrices.put(coin, BigDecimal.valueOf(coinPrice));
            }
            coinPrices.put("alk", BigDecimal.valueOf(coinGeckoClient.getPrice(ALK_COIN_NAME, Currency.USD).get(ALK_COIN_NAME).get(Currency.USD)));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            coinGeckoClient.shutdown();
        }
        return coinPrices;
    }

}
