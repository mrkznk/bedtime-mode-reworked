package app.bedtimemode

import android.content.ComponentName
import android.content.Context
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** Quick Settings tile — the toggle ColorOS 17 removed from the shade. */
class BedtimeTileService : TileService() {

    companion object {
        fun refresh(ctx: Context) {
            runCatching { requestListeningState(ctx, ComponentName(ctx, BedtimeTileService::class.java)) }
        }
    }

    override fun onStartListening() = update()

    override fun onClick() {
        Bedtime.toggle(this)
        update()
    }

    private fun update() {
        val tile = qsTile ?: return
        Format.refresh(this)
        val st = Bedtime.evaluate(Prefs(this))
        tile.state = if (st.active) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = getString(R.string.tile_label)
        tile.subtitle = when {
            st.active && st.endsAt == Bedtime.FOREVER -> getString(R.string.tile_state_on)
            st.active && st.endsAt != null -> getString(R.string.tile_state_until, Format.time(st.endsAt))
            st.waiting -> getString(R.string.tile_state_waiting)
            st.nextStartAt != null -> getString(R.string.tile_state_from, Format.dayTime(st.nextStartAt))
            else -> getString(R.string.tile_state_off)
        }
        tile.updateTile()
    }
}
