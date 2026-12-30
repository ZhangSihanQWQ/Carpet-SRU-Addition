package carpetsruaddition.mixin.sru.crash_report;

import carpetsruaddition.crashreport.CrashReportCarpetRules;
import net.minecraft.CrashReport;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Inject(method = "constructOrExtractCrashReport", at = @At("RETURN"))
    private static void carpetSruAddition$addCarpetRulesSection(CallbackInfoReturnable<CrashReport> cir) {
        CrashReportCarpetRules.addCrashReportSection(cir.getReturnValue());
    }
}
