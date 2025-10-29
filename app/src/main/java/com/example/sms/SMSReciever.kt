package com.example.sms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.widget.Toast
import androidx.core.app.ActivityCompat

class SMSReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val bundle = intent.extras ?: return
        val pdus = bundle["pdus"] as Array<*>
        val format = bundle.getString("format")

        for (pdu in pdus) {
            val sms = SmsMessage.createFromPdu(pdu as ByteArray, format)
            val sender = sms.originatingAddress
            val message = sms.messageBody.trim().lowercase()

            if (sender == "5556" && message == "location") {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

                if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    Toast.makeText(context, "GPS permission missing", Toast.LENGTH_SHORT).show()
                    return
                }

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        val reply = "GPS LAT: ${location.latitude}, LNG: ${location.longitude}"
                        SmsManager.getDefault().sendTextMessage(sender, null, reply, null, null)
                        Toast.makeText(context, "Location sent!", Toast.LENGTH_SHORT).show()
                        locationManager.removeUpdates(this)
                    }
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, null)
            }
        }
    }
}
