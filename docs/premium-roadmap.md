# Premium camera roadmap

All features free, offline, no ads or watermark. Keep default viewfinder simple; expose advanced controls only on demand. Never display unsupported hardware controls as functional.

## Native capture
CameraX/Camera2 capability discovery; tap focus, exposure compensation, zoom, flash, lens switching, timer, grid. Pro controls: ISO, shutter, white balance, manual focus, AE/AF lock, RAW DNG where supported. Optional histogram, zebra, focus peaking, bracketing and long exposure. Test each on physical hardware.

## Enhancement
Adaptive tone mapping, highlight protection, local contrast, colour correction, edge-preserving denoise, adaptive sharpening. Evaluate licensed mobile neural models separately; preserve identity and original files. No generative reconstruction by default. Portrait, event, landscape and night presets; batch processing; full-resolution export. Multi-frame HDR requires actual bracketed frames and alignment, not a single-image filter.

## Acceptance
Build and lint pass; test capture, rotation, permissions, cancellation, storage, memory, and image quality. Compare identical scenes against stock camera. Benchmark latency and battery. No internet permission. Label unsupported features accurately. Debug APK is a prototype, not a production release.
