package com.example.ranking.ui.screens.ranking

/**
 * Tur numarasını kullanıcıya gösterilecek etikete çevirir.
 *
 * 🔴 Çift elemede büyük final ve rövanş finali, bracket'in normal turlarıyla
 * karışmasın diye motorda özel numaralarla işaretlenir (1000/1001 —
 * `EliminationSystem.DOUBLE_GRAND_FINAL_ROUND`). Ekranda ham gösterilince
 * kullanıcı "1000. Tur" görüyordu (ölçüldü 2026-09-02, 1-100 listesiyle çift
 * eleme koşumu). Gruplu elemede de round=0 "0. Tur" diye görünüyordu; orası
 * tek bir tur değil, grup içi lig maçlarının havuzu.
 */
internal fun turEtiketi(round: Int): String = when (round) {
    0 -> "Grup Aşaması"
    1000 -> "Büyük Final"
    1001 -> "Rövanş Finali"
    else -> "$round. Tur"
}
