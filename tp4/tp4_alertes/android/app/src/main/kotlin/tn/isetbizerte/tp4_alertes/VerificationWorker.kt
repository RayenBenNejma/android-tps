package tn.isetbizerte.tp4_alertes

import android.content.Context
import android.os.BatteryManager
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import java.util.concurrent.TimeUnit

class VerificationWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val seuil = inputData.getInt(CLE_SEUIL, 20)
        val niveau = applicationContext
            .getSystemService(BatteryManager::class.java)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        Log.d("TP4", "Vérification : batterie $niveau % (seuil $seuil %)")

        if (niveau in 0..seuil && Alertes.autorisee(applicationContext)) {
            Alertes.creerCanal(applicationContext)
            Alertes.afficher(
                applicationContext,
                "Batterie faible",
                "Niveau $niveau % (seuil $seuil %)",
            )
        }
        return Result.success()
    }

    companion object {
        const val CLE_SEUIL = "seuil"
        const val NOM = "verification_periodique"
    }
}

class Planificateur(context: Context) : MethodChannel.MethodCallHandler {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "planifier" -> {
                val seuil = lireSeuil(call, result) ?: return
                val requete = PeriodicWorkRequestBuilder<VerificationWorker>(
                    15,
                    TimeUnit.MINUTES,
                )
                    .setInputData(workDataOf(VerificationWorker.CLE_SEUIL to seuil))
                    .build()
                workManager.enqueueUniquePeriodicWork(
                    VerificationWorker.NOM,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    requete,
                )
                result.success(null)
            }
            "maintenant" -> {
                val seuil = lireSeuil(call, result) ?: return
                val requete = OneTimeWorkRequestBuilder<VerificationWorker>()
                    .setInputData(workDataOf(VerificationWorker.CLE_SEUIL to seuil))
                    .build()
                workManager.enqueue(requete)
                result.success(null)
            }
            "annuler" -> {
                workManager.cancelUniqueWork(VerificationWorker.NOM)
                result.success(null)
            }
            else -> result.notImplemented()
        }
    }

    private fun lireSeuil(
        call: MethodCall,
        result: MethodChannel.Result,
    ): Int? {
        val seuil = call.argument<Int>("seuil") ?: 20
        if (seuil !in 0..100) {
            result.error("SEUIL_INVALIDE", "Le seuil doit être compris entre 0 et 100", null)
            return null
        }
        return seuil
    }
}
