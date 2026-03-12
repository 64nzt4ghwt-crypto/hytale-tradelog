package com.howlstudio.tradelog;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
/** TradeLog — Record and audit all player trades. /tradelog to search by player or item. */
public final class TradeLogPlugin extends JavaPlugin {
    private TradeLogger log;
    public TradeLogPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[TradeLog] Loading...");
        log=new TradeLogger(getDataDirectory());
        CommandManager.get().register(log.getTradeLogCommand());
        CommandManager.get().register(log.getRecordTradeCommand());
        System.out.println("[TradeLog] Ready. "+log.getCount()+" trade records.");
    }
    @Override protected void shutdown(){if(log!=null)log.save();System.out.println("[TradeLog] Stopped.");}
}
