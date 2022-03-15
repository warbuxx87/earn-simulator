package simulator.conf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Constants {

    public static final int OFFSET = 100;
    public static final int BLOCK_OF_FIRST_DEPOSIT = 11560575;
    public static final double TEN_TO_18 = Math.pow(10, 18);
    public static final String DIVIDER = "=======================================================================================";
    public static final String ALK_COIN_NAME = "alkemi-network-dao-token";
    public static final String ALK_CONTRACT_ADDRESS = "0x6c16119b20fa52600230f074b349da3cb861a7e3";
    public static final String WETH_CONTRACT_ADDRESS = "0x1f52453b32bfab737247114d56d756a6c37dd9ef";
    public static final String USDC_CONTRACT_ADDRESS = "0xa0b86991c6218b36c1d19d4a2e9eb0ce3606eb48";
    public static final String DAI_CONTRACT_ADDRESS = "0x6b175474e89094c44da98b954eedeac495271d0f";
    public static final String WBTC_CONTRACT_ADDRESS = "0x2260fac5e5542a773aa44fbcfedf7c193bc2c599";
    public static final String ETHERSCAN_API_KEY = "***REMOVED***";
    public static final String ALKEMI_API_HISTORY_URL = "https://api.alkemi.network/history";
    public static final String ALKEMI_API_MARKETS_URL = "https://api.alkemi.network/markets";
    public static final String ALKEMI_API_ACCOUNTS_URL = "https://api.alkemi.network/accounts";
    public static final String ETHERSCAN_ACCOUNT_URL = "https://api.etherscan.io/api?module=account"
            + "&action=tokentx"
            + "&contractaddress=" + ALK_CONTRACT_ADDRESS
            + "&page=1"
            + "&offset=" + OFFSET
            + "&sort=desc"
            + "&apikey=" + ETHERSCAN_API_KEY;
    public static final ArrayList<String> supportedCoins = new ArrayList<>();
    public static final Map<String, String> supportedCoinNames = new HashMap<>();

    static {
        supportedCoinNames.put("bitcoin", "WBTC");
        supportedCoinNames.put("usd-coin", "USDC");
        supportedCoinNames.put("dai", "DAI");
        supportedCoinNames.put("ethereum", "WETH");
        final Iterator<Map.Entry<String, String>> iterator = supportedCoinNames.entrySet().iterator();
        while (iterator.hasNext()) {
            supportedCoins.add(iterator.next().getKey());
        }
    }

}
