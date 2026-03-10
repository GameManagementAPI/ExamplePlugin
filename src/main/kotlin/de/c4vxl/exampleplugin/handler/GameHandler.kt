package de.c4vxl.exampleplugin.handler

import de.c4vxl.exampleplugin.Main
import de.c4vxl.gamemanager.gma.event.game.GameWorldLoadedEvent
import de.c4vxl.gamemanager.gma.event.player.GamePlayerEquipEvent
import de.c4vxl.gamemanager.gma.event.player.GamePlayerRespawnEvent
import de.c4vxl.gamemanager.gma.player.GMAPlayer.Companion.gma
import de.c4vxl.gamemanager.language.Language.Companion.language
import de.c4vxl.gamemanager.utils.ItemBuilder
import org.bukkit.Bukkit
import org.bukkit.GameRules
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.player.PlayerDropItemEvent

class GameHandler : Listener {
    init {
        Bukkit.getPluginManager().registerEvents(this, Main.instance)
    }

    @EventHandler
    fun onEquip(event: GamePlayerEquipEvent) {
        val dropHandler = object : ItemBuilder.ItemEventHandler<PlayerDropItemEvent> {
            override fun handle(event: PlayerDropItemEvent) {
                event.isCancelled = true
            }
        }

        val player = event.player.bukkitPlayer

        player.inventory.setItem(0, ItemBuilder(
            Material.DIAMOND_SWORD,
            name = player.language.child("example").getCmp("game.sword.name"),
            unbreakable = true
        )
            .onEvent(PlayerDropItemEvent::class.java, dropHandler)
            .build())

        player.inventory.setItem(1, ItemBuilder(
            Material.GOLDEN_APPLE,
            amount = 5
        )
            .onEvent(PlayerDropItemEvent::class.java, dropHandler)
            .build())
    }

    @EventHandler
    fun onWorldLoad(event: GameWorldLoadedEvent) {
        event.map.world?.setGameRule(GameRules.KEEP_INVENTORY, true)
    }

    @EventHandler
    fun onRespawn(event: GamePlayerRespawnEvent) {
        event.player.eliminate(event.killer)
    }

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        if (!event.player.gma.isInGame)
            return

        event.isCancelled = true
    }
}