package me.qiooip.lazarus.modules.factions.commands.command;

import me.qiooip.lazarus.factions.FactionPlayer;
import me.qiooip.lazarus.factions.enums.ChatType;
import me.qiooip.lazarus.factions.enums.Role;
import me.qiooip.lazarus.factions.event.FactionChatEvent;
import me.qiooip.lazarus.factions.type.PlayerFaction;
import me.qiooip.lazarus.modules.factions.commands.FactionSubCommand;
import me.qiooip.lazarus.modules.factions.commands.FactionsCommandContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Collections;

public final class ChatPlayerCommands {

    private ChatPlayerCommands() {
    }

    public static final class ChatCommand extends FactionSubCommand {

        public ChatCommand(FactionsCommandContext context) {
            super(context, "chat", Collections.singletonList("c"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            FactionPlayer fplayer = faction.getMember(player);

            if(args.length == 0) {
                this.changeChatType(player, fplayer, fplayer.getChatType().nextType());
                return;
            }

            ChatType chatType = ChatType.parseType(args[0]);

            if(chatType != null) {
                if(chatType == ChatType.ALLY && this.settings().factionMaxAllies() <= 0) {
                    sender.sendMessage(this.prefix() + this.messages().factionsAlliesDisabled());
                    return;
                }

                this.changeChatType(player, fplayer, chatType);
                return;
            }

            String message = fplayer.getChatType().getFormat()
                .replace("<player>", player.getName())
                .replace("<message>", this.formatting().joinArray(args, " ", 1));

            FactionChatEvent chatEvent = new FactionChatEvent(player, faction, message);

            if(chatEvent.isCancelled()) {
                return;
            }

            faction.getOnlinePlayers().forEach(recipient -> recipient.sendMessage(message));

            if(fplayer.getChatType() == ChatType.ALLY) {
                faction.getAlliesAsFactions().forEach(ally -> ally.getOnlinePlayers()
                    .forEach(recipient -> recipient.sendMessage(message)));
            }
        }

        private void changeChatType(Player player, FactionPlayer fplayer, ChatType chatType) {
            fplayer.setChatType(chatType);

            player.sendMessage(this.prefix() + this.messages().factionsChatCommandChanged()
                .replace("<type>", chatType.getName()));
        }
    }

    public static final class AnnouncementCommand extends FactionSubCommand {

        public AnnouncementCommand(FactionsCommandContext context) {
            super(context, "announcement", Collections.singletonList("ann"), null, true, false);
        }

        @Override
        public void execute(CommandSender sender, String[] args) {
            if(args.length == 0) {
                sender.sendMessage(this.prefix() + this.messages().factionsAnnouncementUsage());
                return;
            }

            Player player = (Player) sender;
            PlayerFaction faction = this.api().getPlayerFaction(player);

            if(faction == null) {
                player.sendMessage(this.prefix() + this.messages().factionsNotInFactionSelf());
                return;
            }

            if(!faction.getMember(player).getRole().isAtLeast(Role.CAPTAIN)) {
                player.sendMessage(this.prefix() + this.messages().factionsNoPermission()
                    .replace("<role>", Role.CAPTAIN.getName()));
                return;
            }

            if(args[0].equalsIgnoreCase("remove") || args[0].equalsIgnoreCase("delete")
                || args[0].equalsIgnoreCase("off")) {
                faction.setAnnouncement(null);
                player.sendMessage(this.prefix() + this.messages().factionsAnnouncementRemoved());
                return;
            }

            faction.setAnnouncement(this.formatting().joinArray(args, " ", 1));
            faction.sendMessage(this.prefix() + this.messages().factionsAnnouncementMessage()
                .replace("<message>", faction.getAnnouncement()));
        }
    }
}
