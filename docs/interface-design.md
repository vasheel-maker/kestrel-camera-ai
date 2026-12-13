# Premium interface redesign

Device feedback on 0.2.0: oversized pill buttons, unbalanced shutter, excessive text, persistent editing controls and no native live viewfinder. Replace rather than decorate the utility layout.

Camera screen: immersive live preview, centered ring shutter, symmetrical gallery and camera-switch controls, compact icon toolbar, simple mode strip, optional grid and focus indicator. No editing controls on capture screen. Use 48dp accessible targets, window insets, landscape support and screen-reader descriptions. Do not show fake camera controls.

Editor screen: full-size photo, before/after split comparison, contextual adjustment tray, compact save and back actions. Neutral black surfaces, white typography, restrained warm accent. Show transient status outside image content. Preserve original and make save progress explicit.

Professional controls appear only in Pro mode. Disable unsupported controls using active camera capability and execution checks. Validate on actual devices with screenshots, accessibility checks and capture/edit/save flows. A successful build is not visual acceptance.
