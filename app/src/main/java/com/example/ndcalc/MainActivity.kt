package com.example.ndcalc

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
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
    private lateinit var shutterSpeedReciprocalPrefix: TextView
    private lateinit var shutterSpeedReciprocalSwitch: Switch
    private lateinit var shutterSpeedInput: EditText
    private lateinit var ndFilterSeekBar1: SeekBar
    private lateinit var ndFilterLabel1: TextView
    private lateinit var ndFilterSeekBar2: SeekBar
    private lateinit var ndFilterLabel2: TextView
    private lateinit var ndFilterSeekBar3: SeekBar
    private lateinit var ndFilterLabel3: TextView
    private lateinit var cplSwitch: Switch
    private lateinit var resultsView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // initialize control elements
        shutterSpeedReciprocalPrefix = findViewById(R.id.shutterSpeedReciprocalPrefix)
        shutterSpeedReciprocalSwitch = findViewById(R.id.shutterSpeedReciprocalSwitch)
        shutterSpeedInput = findViewById(R.id.shutterSpeedInput)

        ndFilterSeekBar1 = findViewById(R.id.ndFilterSeekBar1)
        ndFilterLabel1 = findViewById(R.id.ndFilterLabel1)

        ndFilterSeekBar2 = findViewById(R.id.ndFilterSeekBar2)
        ndFilterLabel2 = findViewById(R.id.ndFilterLabel2)

        ndFilterSeekBar3 = findViewById(R.id.ndFilterSeekBar3)
        ndFilterLabel3 = findViewById(R.id.ndFilterLabel3)

        cplSwitch = findViewById(R.id.cplSwitch)
        resultsView = findViewById(R.id.resultView)

        // initialize state
        ndFilterSeekBar1.progress = INITIAL_FILTER_PROGRESS
        ndFilterSeekBar1.max = ND_FILTERS.size - 1
        setNDLabel(ndFilterSeekBar1.progress, ndFilterLabel1)

        ndFilterSeekBar2.progress = INITIAL_FILTER_PROGRESS
        ndFilterSeekBar2.max = ND_FILTERS.size - 1
        setNDLabel(ndFilterSeekBar2.progress, ndFilterLabel2)

        ndFilterSeekBar3.progress = INITIAL_FILTER_PROGRESS
        ndFilterSeekBar3.max = ND_FILTERS.size - 1
        setNDLabel(ndFilterSeekBar3.progress, ndFilterLabel3)

        ndFilterSeekBar1.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                Log.i(TAG, "Seek bar changed: $progress")
                setNDLabel(progress, ndFilterLabel1)
                calcShutterSpeed()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        ndFilterSeekBar2.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                Log.i(TAG, "Seek bar changed: $progress")
                setNDLabel(progress, ndFilterLabel2)
                calcShutterSpeed()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        ndFilterSeekBar3.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                Log.i(TAG, "Seek bar changed: $progress")
                setNDLabel(progress, ndFilterLabel3)
                calcShutterSpeed()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })

        shutterSpeedInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                Log.i(TAG, "Text changed: $s")
                calcShutterSpeed()
            }

        })

        shutterSpeedReciprocalSwitch.setOnCheckedChangeListener(
            object : CompoundButton.OnCheckedChangeListener {
                override fun onCheckedChanged(buttonView: CompoundButton?, isChecked: Boolean) {
                    shutterSpeedReciprocalPrefix.visibility = if (isChecked) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                    calcShutterSpeed()
                }
            })

        cplSwitch.setOnCheckedChangeListener(object : CompoundButton.OnCheckedChangeListener {
            override fun onCheckedChanged(buttonView: CompoundButton?, isChecked: Boolean) {
                calcShutterSpeed()
            }
        })
    }

    private fun setNDLabel(progress: Int, label: TextView) {
        var ndText: String
        if (ND_FILTERS[progress] == 1) {
            ndText = "No Filter"
        } else {
            ndText = buildString {
                append("ND ")
                append(ND_FILTERS[progress].toString())
            }
        }
        label.text = ndText
    }

    private fun calcShutterSpeed() {
        // Early return if input is empty
        if (shutterSpeedInput.text.isEmpty()) {
            resultsView.text = buildString {
                append("Please input shutter speed!")
            }
            return
        }

        // Get value of input shutter speed and ND filter
        var inputShutterSpeed = shutterSpeedInput.text.toString().toDouble()
        var nd = ND_FILTERS[ndFilterSeekBar1.progress] *
                ND_FILTERS[ndFilterSeekBar2.progress] *
                ND_FILTERS[ndFilterSeekBar3.progress]
        if (cplSwitch.isChecked) {
            nd *= CPL_ND
        }

        // Calculate output shutter speed
        var outputShutterSpeed = if (shutterSpeedReciprocalSwitch.isChecked) {
            (1 / inputShutterSpeed) * nd
        } else {
            inputShutterSpeed * nd
        }

        // Update UI
        var outputText = if (outputShutterSpeed < 1) {
            "1 / %.0f".format(1 / outputShutterSpeed)
        } else {
            "%.1f".format(outputShutterSpeed)
        }

        resultsView.text = buildString {
            append("Resulting Shutter Speed: ")
            append(outputText)
            append("s")
        }
    }
}