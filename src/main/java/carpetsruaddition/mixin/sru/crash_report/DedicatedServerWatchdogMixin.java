package carpetsruaddition.mixin.sru.crash_report;

import carpetsruaddition.crashreport.CrashReportCarpetRules;
import net.minecraft.server.dedicated.DedicatedServerWatchdog;
import net.minecraft.util.crash.CrashReport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
//? if >=1.21.2 {
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? } else {
/*import org.spongepowered.asm.mixin.injection.ModifyVariable;
*///? }

@Mixin(DedicatedServerWatchdog.class)
public abstract class DedicatedServerWatchdogMixin {
    //? if >=1.21.2 {
    // ClientWatchdog also calls this factory.
    @Inject(method = "createCrashReport", at = @At("RETURN"))
    private static void carpetSruAddition$addCarpetRulesSection(CallbackInfoReturnable<CrashReport> cir) {
        CrashReportCarpetRules.addCrashReportSection(cir.getReturnValue());
    }
    //? } else {
    /*// The watchdog used to construct the report inline in run().
    @ModifyVariable(method = "run", at = @At("STORE"), ordinal = 0)
    private CrashReport carpetSruAddition$addCarpetRulesSection(CrashReport report) {
        CrashReportCarpetRules.addCrashReportSection(report);
        return report;
    }
    *///? }
}
