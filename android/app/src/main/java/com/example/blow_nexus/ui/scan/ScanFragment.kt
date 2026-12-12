package com.example.blow_nexus.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.di.appContainer
import com.example.blow_nexus.core.network.ApiResult
import com.example.blow_nexus.core.network.dto.AttendanceCheckInResult
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlinx.coroutines.launch

class ScanFragment : Fragment() {
    private var host: FrameLayout? = null
    private var scanScreen: ScrollView? = null
    private var previewView: PreviewView? = null
    private var camera: Camera? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private val scanner by lazy { BarcodeScanning.getClient() }
    private val cameraExecutor: ExecutorService by lazy { Executors.newSingleThreadExecutor() }
    @Volatile private var scanInProgress = false
    private var flashEnabled = false

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) bindCamera() else toast("Cáº§n cho phÃ©p camera Ä‘á»ƒ quÃ©t mÃ£ QR.")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val root = FrameLayout(requireContext())
        scanScreen = inflater.inflate(R.layout.tv_screen_attendance_scan, root, false) as ScrollView
        root.addView(scanScreen)
        host = root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val screen = scanScreen ?: return
        val frame = screen.findViewById<FrameLayout>(R.id.member_scan_frame)
        val placeholder = frame.getChildAt(0)
        previewView = PreviewView(requireContext()).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
        frame.addView(previewView, 0, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        placeholder?.bringToFront()
        frame.setOnClickListener { bindCamera() }
        val flashButton = screen.findViewById<TextView>(R.id.member_scan_flash)
        updateFlashButton(flashButton)
        flashButton.setOnClickListener { button ->
            flashEnabled = !flashEnabled
            camera?.cameraControl?.enableTorch(flashEnabled)
            updateFlashButton(button as TextView)
        }
        screen.findViewById<TextView>(R.id.member_scan_back).setOnClickListener { findNavController().navigateUp() }

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            bindCamera()
        } else {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun bindCamera() {
        val preview = previewView ?: return
        if (scanInProgress || !isAdded) return
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermission.launch(Manifest.permission.CAMERA)
            return
        }
        val future = ProcessCameraProvider.getInstance(requireContext())
        future.addListener({
            if (!isAdded || previewView !== preview || scanInProgress) return@addListener
            try {
                val provider = future.get()
                cameraProvider = provider
                val cameraPreview = Preview.Builder().build().also { it.surfaceProvider = preview.surfaceProvider }
                val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    val image = imageProxy.image
                    if (image == null || scanInProgress) {
                        imageProxy.close()
                    } else {
                        scanner.process(InputImage.fromMediaImage(image, imageProxy.imageInfo.rotationDegrees))
                            .addOnSuccessListener { codes ->
                                val raw = codes.firstOrNull { it.format == Barcode.FORMAT_QR_CODE }?.rawValue
                                if (!raw.isNullOrBlank() && !scanInProgress) {
                                    scanInProgress = true
                                    provider.unbindAll()
                                    submitAttendance(raw)
                                }
                            }
                            .addOnCompleteListener { imageProxy.close() }
                    }
                }
                provider.unbindAll()
                camera = provider.bindToLifecycle(viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, cameraPreview, analysis)
                camera?.cameraControl?.enableTorch(flashEnabled)
            } catch (_: Exception) {
                toast("KhÃ´ng thá»ƒ má»Ÿ camera trÃªn thiáº¿t bá»‹ nÃ y.")
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun submitAttendance(token: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            when (val result = requireContext().appContainer.attendanceRepository.checkIn(token)) {
                is ApiResult.Success -> showSuccess(result.value)
                is ApiResult.Failure -> {
                    toast(result.error.message ?: when (result.error.code) {
                        "NOT_REGISTERED" -> "Báº¡n chÆ°a Ä‘Äƒng kÃ½ sá»± kiá»‡n nÃ y."
                        "ALREADY_CHECKED_IN" -> "TÃ i khoáº£n Ä‘Ã£ Ä‘iá»ƒm danh sá»± kiá»‡n nÃ y rá»“i."
                        "QR_EXPIRED" -> "MÃ£ QR Ä‘Ã£ háº¿t háº¡n, hÃ£y xin mÃ£ má»›i."
                        else -> "KhÃ´ng thá»ƒ Ä‘iá»ƒm danh. Vui lÃ²ng thá»­ láº¡i."
                    })
                    scanInProgress = false
                    scanScreen?.postDelayed({ if (isAdded && !scanInProgress) bindCamera() }, 900)
                }
            }
        }
    }

    private fun updateFlashButton(button: TextView) {
        val icon = "ϟ"
        val label = if (flashEnabled) "Tắt đèn flash" else "Bật đèn flash"
        val buttonText = SpannableString("$icon   $label")
        val iconColor = ContextCompat.getColor(
            requireContext(),
            if (flashEnabled) R.color.flash_icon_on else R.color.flash_icon_off
        )
        buttonText.setSpan(ForegroundColorSpan(iconColor), 0, icon.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        button.text = buttonText
    }

    private fun showSuccess(result: AttendanceCheckInResult) {
        val root = host ?: return
        val screen = scanScreen ?: return
        val success = layoutInflater.inflate(R.layout.tv_screen_attendance_success, root, false) as ScrollView
        success.findViewById<TextView>(R.id.attendance_success_event).text = result.eventTitle
        success.findViewById<TextView>(R.id.attendance_success_details).text = buildString {
            append("ThÃ nh viÃªn: ${result.fullName ?: "ThÃ nh viÃªn #${result.userId}"}")
            append("\n\nMSSV: ${result.studentId ?: result.userId.toString()}")
            append("\n\nThá»i gian: ${result.checkedInAt}")
            append("\n\nTráº¡ng thÃ¡i: ÄÃ£ Ä‘iá»ƒm danh")
        }
        success.findViewById<TextView>(R.id.member_attendance_success_back).setOnClickListener { resetScanner() }
        success.findViewById<TextView>(R.id.member_attendance_home).setOnClickListener { findNavController().navigate(R.id.homeFragment) }
        success.findViewById<TextView>(R.id.member_attendance_history).setOnClickListener { findNavController().navigate(R.id.profileFragment) }
        root.addView(success)
        screen.visibility = View.GONE
    }

    private fun resetScanner() {
        host?.getChildAt(1)?.let { host?.removeView(it) }
        scanScreen?.visibility = View.VISIBLE
        scanInProgress = false
        bindCamera()
    }

    private fun toast(message: String) {
        context?.let { Toast.makeText(it, message, Toast.LENGTH_LONG).show() }
    }

    override fun onDestroyView() {
        camera?.cameraControl?.enableTorch(false)
        flashEnabled = false
        cameraProvider?.unbindAll()
        camera = null
        cameraProvider = null
        previewView = null
        scanScreen = null
        host = null
        super.onDestroyView()
    }

    override fun onDestroy() {
        cameraExecutor.shutdown()
        scanner.close()
        super.onDestroy()
    }
}
