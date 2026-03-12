package com.howlstudio.tradelog;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
public class TradeLogger {
    private final Path dataDir;
    private final List<String> records=new ArrayList<>();
    private static final int MAX=5000;
    public TradeLogger(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getCount(){return records.size();}
    public void addRecord(String a,String b,String offered,String received){
        String r=System.currentTimeMillis()+"|"+a+"|"+b+"|"+offered+"|"+received;
        synchronized(records){records.add(r);if(records.size()>MAX)records.remove(0);}
    }
    public void save(){try{synchronized(records){Files.writeString(dataDir.resolve("trades.txt"),String.join("\n",records));}}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("trades.txt");if(!Files.exists(f))return;records.addAll(Files.readAllLines(f));}catch(Exception e){}}
    public AbstractPlayerCommand getTradeLogCommand(){
        return new AbstractPlayerCommand("tradelog","[Staff] View trade log. /tradelog [player] [last <n>]"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+");int limit=15;String filter=null;
                for(int i=0;i<args.length;i++){if(args[i].equalsIgnoreCase("last")&&i+1<args.length){try{limit=Integer.parseInt(args[i+1]);i++;}catch(Exception e){}}else if(!args[i].isEmpty())filter=args[i].toLowerCase();}
                synchronized(records){
                    var show=new ArrayList<String>();
                    for(int i=records.size()-1;i>=0&&show.size()<limit;i--){String r=records.get(i);if(filter==null||r.toLowerCase().contains(filter))show.add(r);}
                    if(show.isEmpty()){playerRef.sendMessage(Message.raw("[TradeLog] No trades"+(filter!=null?" for "+filter:"")+"."));return;}
                    playerRef.sendMessage(Message.raw("[TradeLog] "+show.size()+" trades"+(filter!=null?" ("+filter+")":"")+":"));
                    for(String r:show){String[]p=r.split("\\|",5);if(p.length<5)continue;long ago=(System.currentTimeMillis()-Long.parseLong(p[0]))/1000;playerRef.sendMessage(Message.raw("  §e"+p[1]+"§r↔§e"+p[2]+"§r: gave §6"+p[3]+"§r got §6"+p[4]+"§r ("+ago+"s ago)"));}
                }
            }
        };
    }
    public AbstractPlayerCommand getRecordTradeCommand(){
        return new AbstractPlayerCommand("recordtrade","Record a trade. /recordtrade <playerA> <playerB> <A_gave> <B_gave>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",4);if(args.length<4){playerRef.sendMessage(Message.raw("Usage: /recordtrade <A> <B> <A_gave> <B_gave>"));return;}
                addRecord(args[0],args[1],args[2],args[3]);save();playerRef.sendMessage(Message.raw("[TradeLog] Recorded: §e"+args[0]+"§r↔§e"+args[1]));
            }
        };
    }
}
