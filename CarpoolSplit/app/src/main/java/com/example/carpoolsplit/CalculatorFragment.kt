package com.example.carpoolsplit

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.card.MaterialCardView
import com.google.android.material.slider.Slider
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.math.RoundingMode

class CalculatorFragment : Fragment(R.layout.fragment_calculator) {

    private var shareText: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val layoutDistance = view.findViewById<TextInputLayout>(R.id.layoutDistance)
        val layoutFuel = view.findViewById<TextInputLayout>(R.id.layoutFuel)
        val layoutToll = view.findViewById<TextInputLayout>(R.id.layoutToll)
        val etDistance = view.findViewById<TextInputEditText>(R.id.etDistance)
        val etFuel = view.findViewById<TextInputEditText>(R.id.etFuel)
        val etToll = view.findViewById<TextInputEditText>(R.id.etToll)
        val spinner = view.findViewById<Spinner>(R.id.spinnerVehicle)
        val tvVehicleError = view.findViewById<TextView>(R.id.tvVehicleError)
        val rbReturn = view.findViewById<RadioButton>(R.id.rbReturn)
        val tvPeople = view.findViewById<TextView>(R.id.tvPeople)
        val slider = view.findViewById<Slider>(R.id.sliderPeople)
        val btnCalculate = view.findViewById<Button>(R.id.btnCalculate)
        val card = view.findViewById<MaterialCardView>(R.id.cardResult)
        val tvTotal = view.findViewById<TextView>(R.id.tvTotal)
        val tvPerPerson = view.findViewById<TextView>(R.id.tvPerPerson)
        val tvPerKm = view.findViewById<TextView>(R.id.tvPerKm)
        val tvRecommendation = view.findViewById<TextView>(R.id.tvRecommendation)
        val btnShare = view.findViewById<Button>(R.id.btnShare)

        // Spinner: position 0 is a prompt, so "nothing selected" can be caught
        val vehicleNames = listOf("Select vehicle", "Compact", "Sedan", "MPV / SUV")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, vehicleNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        slider.addOnChangeListener { _, value, _ ->
            tvPeople.text = "People sharing (including driver): ${value.toInt()}"
        }
        tvPeople.text = "People sharing (including driver): ${slider.value.toInt()}"

        btnCalculate.setOnClickListener {
            layoutDistance.error = null
            layoutFuel.error = null
            layoutToll.error = null
            tvVehicleError.visibility = View.GONE

            val vehicle = when (spinner.selectedItemPosition) {
                1 -> VehicleType.COMPACT
                2 -> VehicleType.SEDAN
                3 -> VehicleType.MPV_SUV
                else -> null
            }
            val people = slider.value.toInt()

            when (val result = InputValidator.validate(
                etDistance.text?.toString(),
                etFuel.text?.toString(),
                etToll.text?.toString(),
                vehicle,
                people
            )) {
                is ValidationResult.Failure -> {
                    card.visibility = View.GONE
                    layoutDistance.error = result.errors[InputValidator.FIELD_DISTANCE]
                    layoutFuel.error = result.errors[InputValidator.FIELD_FUEL]
                    layoutToll.error = result.errors[InputValidator.FIELD_TOLL]
                    result.errors[InputValidator.FIELD_VEHICLE]?.let {
                        tvVehicleError.text = it
                        tvVehicleError.visibility = View.VISIBLE
                    }
                    // The slider can't go out of range, but show the message if it ever does
                    result.errors[InputValidator.FIELD_PEOPLE]?.let { tvPeople.error = it }
                }
                is ValidationResult.Success -> {
                    val input = result.input
                    val r = CostCalculator.calculate(
                        input.distanceKm, input.fuelPrice, input.toll,
                        input.vehicle, rbReturn.isChecked, input.people
                    )
                    tvTotal.text = "Total trip cost: RM${r.total.toPlainString()}"
                    tvPerPerson.text = "Each person pays: RM${r.perPerson.toPlainString()}"
                    tvPerKm.text = "Cost per km per person: RM" +
                            r.perKmPerPerson.setScale(2, RoundingMode.HALF_UP).toPlainString()
                    tvRecommendation.text = r.recommendation
                    card.visibility = View.VISIBLE

                    val tripType = if (rbReturn.isChecked) "return" else "one-way"
                    shareText = "Carpool trip: ${r.distanceKm.stripTrailingZeros().toPlainString()} km " +
                            "$tripType, total RM${r.total.toPlainString()}, " +
                            "RM${r.perPerson.toPlainString()} each (${input.people} people)."
                    TripStorage.save(
                        requireContext(),
                        SavedTrip(
                            distanceKm = r.distanceKm.stripTrailingZeros().toPlainString(),
                            tripType = tripType,
                            vehicle = vehicleNames[spinner.selectedItemPosition],
                            people = input.people,
                            total = r.total.toPlainString(),
                            perPerson = r.perPerson.toPlainString(),
                            perKm = r.perKmPerPerson.setScale(2, RoundingMode.HALF_UP).toPlainString(),
                            recommendation = r.recommendation,
                            savedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

        btnShare.setOnClickListener {
            if (shareText.isNotBlank()) {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                startActivity(Intent.createChooser(send, "Share trip result"))
            }
        }
    }
}