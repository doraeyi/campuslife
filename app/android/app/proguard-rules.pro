# google_mlkit_text_recognition 的外掛會引用所有語言的辨識模型，
# 但 app 只打包了中文（與內建的拉丁字母）模型。沒打包的語言類別在 R8 縮減時找不到，
# 這些類別執行時也不會被用到，所以告訴 R8 不用警告。
-dontwarn com.google.mlkit.vision.text.devanagari.**
-dontwarn com.google.mlkit.vision.text.japanese.**
-dontwarn com.google.mlkit.vision.text.korean.**
-dontwarn com.google.mlkit.vision.text.chinese.**
