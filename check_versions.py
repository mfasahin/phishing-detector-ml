import pandas
import sklearn
import numpy
import joblib
import skl2onnx
import onnx
import onnxruntime
import scipy

def get_version(pkg):
    try:
        return pkg.__version__
    except AttributeError:
        return "UNKNOWN"

print(f"pandas=={get_version(pandas)}")
print(f"scikit-learn=={get_version(sklearn)}")
print(f"numpy=={get_version(numpy)}")
print(f"joblib=={get_version(joblib)}")
print(f"skl2onnx=={get_version(skl2onnx)}")
print(f"onnx=={get_version(onnx)}")
print(f"onnxruntime=={get_version(onnxruntime)}")
print(f"scipy=={get_version(scipy)}")
