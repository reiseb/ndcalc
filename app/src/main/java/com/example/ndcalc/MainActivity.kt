package com.example.ndcalc

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

private const val TAG = "MainActivity"
private const val INITIAL_FILTER_PROGRESS = 0
private const val CPL_ND = 2
private val ND_FILTERS = arrayOf(1, 8, 64, 512, 1000, 2000)

class MainActivity : AppCompatActivity() {
    private lateinit var shutterSpeedInput: EditText
    private lateinit var ndFilterSeekBar: SeekBar
    private lateinit var ndFilterLabel: TextView
    private lateinit var cplSwitch: Switch
    private lateinit var resultsView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        shutterSpeedInput = findViewById(R.id.shutterSpeedInput)
        ndFilterSeekBar = findViewById(R.id.ndFilterSeekBar)
        ndFilterLabel = findViewById(R.id.ndFilterLabel)
        cplSwitch = findViewById(R.id.cplSwitch)
        resultsView = findViewById(R.id.resultView)

        // initialize state
        ndFilterSeekBar.progress = INITIAL_FILTER_PROGRESS
        ndFilterSeekBar.max = ND_FILTERS.size - 1
        setNDLabel()

        ndFilterSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                Log.i(TAG, "Seek bar changed: $progress")

                setNDLabel()
                calcShutterSpeed()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        shutterSpeedInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
            }

            override fun afterTextChanged(s: Editable?) {
                Log.i(TAG, "Text changed: $s")
                calcShutterSpeed()
            }

        })

        cplSwitch.setOnCheckedChangeListener(object: CompoundButton.OnCheckedChangeListener{
            override fun onCheckedChanged(
                buttonView: CompoundButton?,
                isChecked: Boolean
            ) {
                calcShutterSpeed()
            }
        })
    }

    private fun setNDLabel() {
        var ndText: String
        if (ND_FILTERS[ndFilterSeekBar.progress] == 1) {
            ndText = "No Filter"
        } else {
            ndText = buildString {
                append("ND ")
                append(ND_FILTERS[ndFilterSeekBar.progress].toString())
            }
        }
        ndFilterLabel.text = ndText
    }

    private fun calcShutterSpeed() {
        // Early return if input is empty
        if (shutterSpeedInput.text.isEmpty()){
            resultsView.text = buildString {
                append("Please input shutter speed!")
            }
            return
        }

        // Get value of input shutter speed and ND filter
        var inputShutterSpeed = shutterSpeedInput.text.toString().toDouble()
        var nd = ND_FILTERS[ndFilterSeekBar.progress]
        if (cplSwitch.isChecked) {
            nd *= CPL_ND
        }

        // Calculate output shutter speed
        var outputShutterSpeed = (1 / inputShutterSpeed) * nd

        // Update UI
        var outputText: String

        if (outputShutterSpeed < 1) {
            outputText = "1 / %.0f".format(1 / outputShutterSpeed)
        } else {
            outputText = "%.1f".format(outputShutterSpeed)
        }

        resultsView.text = buildString {
            append("Resulting Shutter Speed: ")
            append(outputText)
            append("s")
        }
    }
}