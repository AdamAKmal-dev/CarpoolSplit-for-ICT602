package com.example.carpoolsplit

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LastTripFragment : Fragment(R.layout.fragment_last_trip) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvEmpty = view.findViewById<TextView>(R.id.tvEmpty)
        val card = view.findViewById<MaterialCardView>(R.id.cardSaved)
        val tvSaved = view.findViewById<TextView>(R.id.tvSaved)

        val trip = TripStorage.load(requireContext())
        if (trip == null) {
            tvEmpty.visibility = View.VISIBLE
            card.visibility = View.GONE
        } else {
            val whenSaved = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault())
                .format(Date(trip.savedAt))
            tvSaved.text = "Saved: $whenSaved\n\n" +
                    "Distance: ${trip.distanceKm} km (${trip.tripType})\n" +
                    "Vehicle: ${trip.vehicle}\n" +
                    "People: ${trip.people}\n\n" +
                    "Total: RM${trip.total}\n" +
                    "Each person: RM${trip.perPerson}\n" +
                    "Per km per person: RM${trip.perKm}\n\n" +
                    trip.recommendation
            tvEmpty.visibility = View.GONE
            card.visibility = View.VISIBLE
        }
    }
}