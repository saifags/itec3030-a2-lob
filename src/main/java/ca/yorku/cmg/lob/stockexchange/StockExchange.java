package ca.yorku.cmg.lob.stockexchange;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import ca.yorku.cmg.lob.orderbook.Ask;
import ca.yorku.cmg.lob.orderbook.Bid;
import ca.yorku.cmg.lob.orderbook.Orderbook;
import ca.yorku.cmg.lob.security.SecurityList;
import ca.yorku.cmg.lob.stockexchange.events.NewsBoard;
import ca.yorku.cmg.lob.stockexchange.tradingagent.TradingAgent;
import ca.yorku.cmg.lob.trader.Trader;
import ca.yorku.cmg.lob.trader.TraderInstitutional;
import ca.yorku.cmg.lob.trader.TraderRetail;
import ca.yorku.cmg.lob.tradestandards.IOrder;

import ca.yorku.cmg.lob.stockexchange.tradingagent.AbstractTradingAgentFactory;
import ca.yorku.cmg.lob.stockexchange.tradingagent.TradingAgentFactory;

public class StockExchange {

    private Orderbook book;
    private NewsBoard newsDesk;
    
    private SecurityList securities = new SecurityList();
    private AccountsList accounts = new AccountsList();
    private ArrayList<TradingAgent> traders = new ArrayList<TradingAgent>();
    private ArrayList<IOrder> log = new ArrayList<>();
    private Map<String, Integer> prices = new HashMap<String, Integer>();
                
    long totalFees = 0;

    public void submitOrder(IOrder order, long time) {
        if (order instanceof Bid) {
            book.getBids().addOrder((Bid) order);
        } else {
            book.getAsks().addOrder((Ask) order);
        }
        log.add(order);
    }

    public int getPrice(String tkr) {
        return(prices.get(tkr));
    }
    
    public String getLogTestSample() {
        String out = "";
        for (IOrder r: log) {
            out += String.format("[%3d  %s  %6d  %6d]", 
                    r.getTrader().getID(), r.getSecurity().getTicker(), r.getPrice(), r.getQuantity());
        }
        return(out);
    }
    
    public StockExchange(){
        book = new Orderbook();
        newsDesk = new NewsBoard(getSecurities());
    }

    public void readPriceListfromFile(String filePath) {
        String line;
        String delimiter = ",";
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(delimiter);
                if (parts.length != 3) {
                    continue;
                }
                String tkr = parts[0].trim();
                String priceStr = parts[2].trim();
                try {
                    int value = Integer.parseInt(priceStr);
                    prices.put(tkr, value);
                } catch (NumberFormatException e) {
                }
            }
        } catch (IOException e) {
        }
    }

    public void readSecurityListfromFile(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean isFirstLine = true; 
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",", -1); 
                if (parts.length >= 2) {
                    String code = parts[0].trim();
                    String description = parts[1].trim();
                    securities.addSecurity(code, description);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void readAccountsListFromFile(String path) {
        AbstractTradingAgentFactory factory = new TradingAgentFactory();
        
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean isFirstLine = true; 
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",", -1); 
                if (parts.length >= 5) {
                    String traderTitle = parts[0].trim();
                    String traderType = parts[1].trim(); 
                    String accType = parts[2].trim();
                    long initBalance = Long.parseLong(parts[3].trim());
                    String tradingStyle = parts[4].trim(); 
                    
                    Trader t;
                    if (traderType.equals("Retail")) {
                        t = new TraderRetail(traderTitle);
                    } else {
                        t = new TraderInstitutional(traderTitle);
                    }
                    
                    if (accType.equals("Basic")) {
                        accounts.addAccount(new AccountBasic(t,initBalance));
                    } else {
                        accounts.addAccount(new AccountPro(t,initBalance));
                    }
                    
                    TradingAgent agent = factory.createAgent(traderType, tradingStyle, t, this, newsDesk);
                    if (agent != null) {
                        traders.add(agent);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void readInitialPositionsFromFile(String path) {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            boolean isFirstLine = true; 
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                String[] parts = line.split(",", -1); 
                if (parts.length >= 3) {
                    Integer tid = Integer.valueOf(parts[0].trim());
                    String tkr = parts[1].trim();
                    Integer count = Integer.valueOf(parts[2].trim());
                    Trader trad = accounts.getTraderByID(tid); 
                    if (trad != null && securities.getSecurityByTicker(tkr) != null) {
                        accounts.getTraderAccount(trad).updatePosition(tkr, count);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void processOrderFile(String path) {
        // Method body unchanged
    }
    
    public String printAskTable(boolean header) { return(book.getAsks().printAllOrders(header)); }
    public String printBidTable(boolean header) { return(book.getBids().printAllOrders(header)); }
    public String printTradesLog(boolean header) { return ""; }
    public String printBalances(boolean header) { return(accounts.debugPrintBalances(header)); }
    public String printFeesCollected(boolean header) { return ""; }
    
    public SecurityList getSecurities() { return securities; }
    public AccountsList getAccounts() { return accounts; }
    public ArrayList<TradingAgent> getTraders() { return traders; }
    public NewsBoard getNewsBoard() { return newsDesk; }
}