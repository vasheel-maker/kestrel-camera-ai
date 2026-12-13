import pathlib, sys, urllib.request
out = pathlib.Path(sys.argv[1])
out.mkdir(parents=True, exist_ok=True)
base = 'https://huggingface.co/eleasm/IAT-ONNX/resolve/6a2bfefd823bbe167fbbfcba13296899ea398afc/onnx/'
for model in ('iat_exposure.onnx', 'iat_lol_v2.onnx'):
    for name in (model, model + '.data'):
        with urllib.request.urlopen(base + name, timeout=90) as response:
            data = response.read(2000000)
        if len(data) < 10000 or len(data) >= 2000000:
            raise RuntimeError('Unexpected model size: ' + name)
        (out / name).write_bytes(data)
with urllib.request.urlopen('https://www.apache.org/licenses/LICENSE-2.0.txt', timeout=60) as response:
    (out / 'IAT-LICENSE.txt').write_bytes(response.read())
(out / 'IAT-ATTRIBUTION.txt').write_text('Illumination Adaptive Transformer, Cui et al., BMVC 2022. Apache-2.0. Original: https://github.com/cuiziteng/Illumination-Adaptive-Transformer ; ONNX export: https://huggingface.co/eleasm/IAT-ONNX ; export revision 6a2bfefd823bbe167fbbfcba13296899ea398afc.\n')
