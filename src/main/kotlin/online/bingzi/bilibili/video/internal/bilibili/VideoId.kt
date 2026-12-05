package online.bingzi.bilibili.video.internal.bilibili

/** BV 是 AV 的可逆编码；转换不需要访问视频详情接口，也不代表视频存在或已收藏。 */
internal object VideoId {
    private const val ALPHABET = "FcwAPNKTMug3GV5Lj7EJnHpWsx4tb8haYeviqBz6rkCy12mUSDQX9RdoZf"
    private const val XOR_CODE = 23442827791579L
    private const val MAX_AID = 1L shl 51

    fun aid(bvid: String): Long {
        require(bvid.length == 12 && bvid.startsWith("BV1")) { "BV号格式无效" }
        val chars = bvid.toCharArray()
        fun swap(a: Int, b: Int) { val old = chars[a]; chars[a] = chars[b]; chars[b] = old }
        swap(3, 9)
        swap(4, 7)
        var value = 0L
        for (i in 3 until chars.size) {
            val digit = ALPHABET.indexOf(chars[i])
            require(digit >= 0) { "BV号字符无效" }
            value = value * 58 + digit
        }
        // 拒绝非标准高位编码，避免掩码将不同输入静默转换为同一AV号。
        require(value >= MAX_AID && value < MAX_AID * 2) { "BV号编码无效" }
        val result = (value and (MAX_AID - 1)) xor XOR_CODE
        require(result > 0) { "视频AV号无效" }
        return result
    }
}
