package com.samsung.networkdiag.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.samsung.networkdiag.databinding.FragmentSettingsBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etBackendUrl.setText(viewModel.backendUrl)

        binding.btnSaveUrl.setOnClickListener {
            viewModel.saveBackendUrl(binding.etBackendUrl.text.toString().trim())
            Toast.makeText(requireContext(), "Saved", Toast.LENGTH_SHORT).show()
        }

        binding.btnUpload.setOnClickListener { viewModel.uploadNow() }

        binding.btnExportCsv.setOnClickListener {
            viewModel.exportCsv(requireContext()) { intent ->
                startActivity(android.content.Intent.createChooser(intent, "Share CSV"))
            }
        }

        binding.btnExportJson.setOnClickListener {
            viewModel.exportJson(requireContext()) { intent ->
                startActivity(android.content.Intent.createChooser(intent, "Share JSON"))
            }
        }

        binding.btnClearData.setOnClickListener {
            viewModel.clearAllData()
            Toast.makeText(requireContext(), "All data cleared", Toast.LENGTH_SHORT).show()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uploadState.collectLatest { state ->
                when (state) {
                    is UploadState.Loading -> binding.btnUpload.isEnabled = false
                    is UploadState.Success -> {
                        binding.btnUpload.isEnabled = true
                        Toast.makeText(requireContext(), "Uploaded ${state.count} events", Toast.LENGTH_SHORT).show()
                    }
                    is UploadState.Error -> {
                        binding.btnUpload.isEnabled = true
                        Toast.makeText(requireContext(), "Upload failed: ${state.message}", Toast.LENGTH_LONG).show()
                    }
                    is UploadState.Idle -> binding.btnUpload.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
