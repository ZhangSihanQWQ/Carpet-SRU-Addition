package carpetsruaddition.mixin.allay.noteblock;

import carpetsruaddition.CarpetSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoteBlock.class)
public class NoteBlockMixin {
    @Inject(method = "playNote", at = @At("HEAD"))
    private void carpetsruaddition$onPlayNote(Entity source, BlockState state, Level level, BlockPos pos, CallbackInfo ci) {
        if (CarpetSettings.allaySilentResonanceEnabled
                && !state.getValue(NoteBlock.INSTRUMENT).worksAboveNoteBlock()
                && !level.getBlockState(pos.above()).isAir()) {
            level.gameEvent(source, GameEvent.NOTE_BLOCK_PLAY, pos);
        }
    }
}
