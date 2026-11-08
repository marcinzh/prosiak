////********************************************************************************
////     This file was generated mechanically by 'sbt devel/run meta'
////********************************************************************************
package prosiak.generator.frontend.metaparser
import prosiak.generator.SrcLoc
import prosiak.generator.common.data.character.CodePoint.Syntax._
import prosiak.generator.frontend.ast.defn._
import prosiak.generator.frontend.ast.expr._
import prosiak.generator.frontend.ast.action._
import prosiak.generator.frontend.typ.Type
object Prosiak {
  object LexerBlueprint extends prosiak.runtime.Felix.Blueprint {
    override val proStateTable: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJzlnId3FUUUxi_Je1FpCWJMAohKUymCIE0UOyAIikiRIk1CEQUFBGxIiSBYUBBFqkovIeWAkr-Ouxv2" +
      "ZXd2Zuub-ebA_Z0tc2d2vrl33s5LTnKGOqidPKugy_Qj9ee7Suqyh6kPn3tRDZ-7lbzdfXj2YMAbTZHb" +
      "t9MD1MF9Or32dK_mcaL28N-n41rmJ9s512EoUOonbeOnb2wLFUQ_MAXa714dqHRngiL9JfBTyKODKj7I" +
      "vV4SOBHy6MDR7eCjXUqlwl9-HHvIJdr877nq_U_-9gf7SqKv03q4RJvO-JPo6zJvFcSsvt1ix-dZjfv9" +
      "Ux7rneGZakYsV0tbVSvq8hlav5z591uyNcrUaph0zSxnb1m_ubPxKB-P-MpJR1nLiOVaaataRV3-LIWz" +
      "FpXL8urXMWK5TtqqTlGXj3pGLNdLW9Ur6vLRwIjlBmmrBkVdPnTNv9m3L4x_LBXueZ10nGsZf3k1NdJy" +
      "Pj6g-SVf411m0-t8fpEm8fm5kncEDaMn794PKD2T1JynxLKHzNfJYxJfY6iv8usPVOqa0ffzuHH9J2Kj" +
      "Nxm_HfqDQPqDIfEPsSz_Q-Hzb4f-U5r1n7Y4_mcsyP9wsL6p-EdaOP8Oo-D5fxamPxqY_zGWzL8p_bFg" +
      "_TjGAfWfh8Q_Hp7_Ccb0JyaYBZ36SdCjPxmsL-MFi_I_5R6ffzUvWZD_V2gqTP9lC-K3Qf9VzfqvWR4_" +
      "Qn8mHzPoDXD8b0L1p8HnfzpY32z8b4H10fF3Msuy-N--z_L_TulujhX5x-q_a0R_LjD-9yzO_zxj-u9b" +
      "GT9WfwFEfyEk_kUW5t8O_cVA_SWA-Jdakv9lAP0PI2dDv340JvRXGNdfaVX8QVbdd_PfxUcW5N_PGrA-" +
      "Ov70-s7_f-mw8v6XXpDv3PO2Unm9VrU0bDCs9zE84k42au7_E3iESfhUKG_h92CrsvUm-HjTsBk-Ajmf" +
      "GdT6HB5tHE2BUvTnTy9o0xPVF6BsJmO7MaUd8Fj97FT4v-XPwS7lU1_Cx52Gr-AjkPO1Qa1v4NHGEVx_" +
      "oz9_ekGbnqh2g7K5B6QbZC98BPvgIwjTFFFToO9BoyrAOcAU6KB7NQ9a39t_4qDRXSe6KNAhxtE_BAGt" +
      "j1oNiqWryHGJr0h_MjK_nKNS788petDDL5r7PwyPUM2v8BEU6bfMTx5hkCNH6-fjd6NqxzT0-QdjMgbb" +
      "9NOtv3mQr__6EHeGCnt07T9VdK8iFyW-KrrAyPxy_pF6T6boQQ-nNPd_Gh6hmjPwEVTR2cxP_s0gR47W" +
      "z8e_RtXOaejzPGMyBtv0062_eZCv__qQ7UxoZv_DKuX-h_Fc8SHzxeE949hVl2hznhHLHjJfHH5Loq_P" +
      "su5cmo0bfFwP7LmazJoZsdwsbdWsqMtn4ljlo6_IEFkya2HEcou0VYuiLp-1MmK5VdqqVVGXz9oYsdwm" +
      "bdWmqMtn-uYf9zcgRxm176fHTcPrj8gt8P5v_4X-HhD26OR_w79ti9w2_NOOSAeWO_p3UZo"
    )
    override val proActionTable: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJzt24d721QQAPADzN6bspy2IRQoBRKSsKHsvWkZZYRRKHuVvaFlQwsEyPpfuZN04vnpnt_JsnRuLf8-" +
      "2bp7dzm_2Jb7tV-hA-dAJ3E4HuntCDgSjoKj4Rg4Fo5LMsfDCehErDgJToZT4FQ4zXE6nAFnwlk9uZh1" +
      "cDZOhmx2B7r5WbMW4c_cX855OTBw5xbYnD2TzY7e6NKeSALRipBJeAXtgleTRzKZnzXhPXjb804hU4d3" +
      "8ejg8S186fmqkKnD13h8g8d5onMD-eFbj85PrO-riyaSs4k8Zm6Nlvuz01v_-WSDcz8sG1G6_419pfun" +
      "s4k8Zm6Nlvuz01v_-WSDcz8sk4lO9ti8C5Tod6atjYEBeqaQH0-JVVOBNdmFSrR_P-6KVd3Amszi9--6" +
      "SGGTqmowlwzg4oG6ZFvgstzlznmv8Iq7fgUe01lmumd9Oj8A78FZuVJpBvnxjFg1E1irZhb58axYNRtY" +
      "q2YO-fGcWDUXWKuGbn4MYhUE1g7s-fPIj-fFqvnAmuwqhU2qqsFc57g6uYeeHLsGufG1DikXwz3XK9H1" +
      "34-ZlIvRzm3n1zv_BiXq8WMm5WK4x3r_7Xzb-TcqUY8fMykXwz3W-2_n286_SYl6_JhJuRjusd5_O3-8" +
      "529Voh4_ZlIuhnus99_Ob-dbzr9ZiXr8mEm5GO6x3v-4z79FiXr8mEm5GO6x3v-4z79ViXr8mEm5GO6x" +
      "3r_1_NuUqMePmZSL4R7r_bfzbeffrkQ9fsykXAz3WO__DiXq8WMm5WK4x3r_1vPvVKIeP2ZSLoZ7rPd_" +
      "lxL1-DGTcjHcY73_dv54z79biXr8mEm5GO6x3v-4z79HiXr8mEm5GO6x3n87f7zn36tEPX7MpFwM91jv" +
      "f9zn36dEPX7MpFwM91jv33r-_UrU48dMysVwj_X-H1CiHm1tGQ_WCJz73rP_PWQC8rOHGwHBlUcaBYXM" +
      "o0MFpTseMwDO-XYEsA0_XdsDILgyDI8PGZSsf6IhEMg_WQMoUWtz_XkqP9uB0vffDhNPJ7Zlj817phag" +
      "rrS-_jxbK4hWPNcgEHLpFXahvf62198GPe9dfxfMrr8vJBayx-ZZX3-t__xp_f63_v2_1JgXxWz6-dtp" +
      "9vl7ObEze2ze68n_ldsFr4HNLZ3_htn8SeP5b475_LeMrMsedxd0hdxueB9JeRmUyDap7mdgv8PRfm7F" +
      "99aHSh8gbW0ZHynR3_9qa8s4GF97-Qoi-0TpY6StLeNTJXr9tbVlfKZE87W1ZVR79ar7ovAvM8VMHT7P" +
      "Ju0pkHJ74Dsk5WVQItukup-B_Q5H-7kV31va76m9qI7vv--V6DOjrS3jYHzt5SuITPs99QOq4_vvRyV6" +
      "_bW1ZfykRPO1tWVUe_Wq-6XwzVTM1OHnbNJvA_rVIeViuGc_-j2xvy96zvuSs315zNwaLfdnp7f-88kf" +
      "zv2wLMLfuX-c817hFXf9XzyWssxSz_pSfgDeg7OyqLSM_HhZrFoOrFWzgvx4RaxaCaxVs4r8eFWsWg2s" +
      "VUM3PwaxCgJrB_b8NeTHa2LVWmBNdigchocNu8mj8xxGb36zz2j09t-sQ2z9B9zZVKU"
    )
    override val proFastCharClass: Array[Byte] = prosiak.runtime.Util.decodeBytes(
      "eJxjZIQCJmZGRhZGDMDEysbOwcnFzcPLxy8gKCQsIgoDYuISklLSjDKycrKysvJIQEFeXhFEKymrqKox" +
      "qmtoamnr6OrpyxsYGhmbyMubmplbyFtaWcvb2NrZY1pIZwAAtcIMKw"
    )
    override val proSlowCharClassBST: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJxjZAAAAAQAAg"
    )
    override val proSlowCharClassLUT: Array[Byte] = prosiak.runtime.Util.decodeBytes(
      "eJxjBAAAAgAC"
    )
  }

  object ParserBlueprint extends prosiak.runtime.Larry.Blueprint {
    override val proActionStride: Int = 53
    override val proGotoStride: Int = 61
    override val proActionTable: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJzVW1msVEUQvV9G4x5NePFLE2OixuXDDxMTY9Toj8ufe4wxMRo1fojG7cNEcMUFBRSFxy7IKquACiKo" +
      "qICAKJsim6ICAi64aznV3Wequ-ZWzzzmvol0pepW1Tl9zjwCzrwnFEVREBWVHq0nM_1bsZPWG1ZH_qnY" +
      "6R9zPqxap-IQ8zX8Xa2RrUd_Vez0V3lfm_6s2CnWOzRB_qjY6Y_y3s2_Z2_-nsebOke36bcsdXBxeFtO" +
      "v7Zzu4VzRL070vntl2od2p_Hm532brdwjqpQ6-gDunVccUxxfHFsha8Dp4-rXfQLP3y1Dv1i4_mbMYd-" +
      "lmoyf7bx_M2YQz9JNZk_2Xj-ZsyhH6WazB9tPH8z5tA-qSZzn43nb8Yc2ivVZO618fzNmEN7pJrMPTae" +
      "vxlz6AepJvMHxpEp22N5pYDslmo67WYcmbI9llMCg3ZJNZ12MY5M2R7LKp0QkJ1STaedjCNTtsdySmDQ" +
      "91JNp-9tPH8z5tB3Uk3md3m8qZP3-Faqyfw2jzd1im7TjixzRx5v6tTW7R6dE3tV_aTimQrVau_u9E2F" +
      "etlDX3fKqTi5dSptz-1itJGJTfS8yfe0nZ8Kv6rE_tp6d120vaWBd0N43hmeN9fyFNddX9xRq7eH_dU1" +
      "t220jat6rdviDhwEtoKmgR10Qr-VtnJVTlvjDhwEtoKmUbt2aqwb-i20haty2hJ34CCwFTQN7KAT-s20" +
      "maty2hx34CDc9jTck32Mx7q-76VzeuOKvqKvuOpt3IGDwFbQNLCDTug3uX5T7gXSJsaR7pwRo_GzTMlQ" +
      "v6Q4tzi79jyvOLO4vLiguKi4zO0vzb2W0nNleIbvNXp8v9Vzll7Ql1KtQ18yjtRsTLZSQL6Qajp9wThS" +
      "szE1YOeEZx-366KNDt-YddrIOFKzMdlKAdkg1XTawDhSszHZSgFZL9V0Ws84UrMx2UoBWSfVdFrHOFKz" +
      "MZlKfdyui9Y6fG3WaS3jSM3GZCsF5HOpptPnjCM1G5OtFJDPpJpOnzGO1GxMtlJevcKDn3ysca5rclRa" +
      "wzhSszHZSgH5VKrp9CnjSM3GZCsFZLVU02k140jNxlSqdH7Bv8t510WrHL4q67SKcaRmY7KVArJSqum0" +
      "knGkZmOylQLyiVTT6RPGkZqNyVYKyAqpptMKxpGajclWCshyqabTcsaRmo3JVgrIMqmm0zLGkbVzYYrG" +
      "zzIlQ_3g-8Tiz8XS0sdSrUMfM47UbEy2UkA-kmo6fcQ4UrMx2UoB-VCq6fQh40jNxmQr5dUrPHjXWOpc" +
      "l-aotJRxpGZjspUC8oFU0-kDxpGajclWCsj7Uk2n9xlHajYmWykg70k1nd5jHKnZmGylgCyRajotYRyp" +
      "2Zhspbx62-eKBr_FUq1DixlHajYmWykg70o1nd5lHKnZmEylPm7XRYscvijrtIhxpGZjspUC8o5U0-kd" +
      "xpGajclWCshCqabTQsaRmo3JVgrIAqmm0wLGkZqNyVYKyNtSTae3GUc2ovHTZtBbUk2ntxhHajYmW6m-" +
      "69BPEnv5XCMtvUlvck0JMnsU1Qe2gqahdUM_n-ZzVU7z4w4cBLaCpuHviW7o59E8rsppXtyBg8BW0DT8" +
      "PdEN_Vyay1U5zY07cBDYCpqGvye69V3nfl7e7rmxNRq9QW9w1du4AweBraBpaN36bk6J_5zGroyJTfz0" +
      "Pc2Rvr6bXeI0u7ErY2ITP31Ps6UP-1mum9XoFunNAl7Gy2ExQjNpJleFzYw7cBDYCpqG1g39DJrBVTnN" +
      "iDtwENgKmoa_J7qhn07TuSqn6XEHDgJbQdPw90S3vuvJn9zbynm98Cf31h7fkFf1Or3OVW_jDhwEtoKm" +
      "oXVDP42mcVVO0-IOHAS2gqbh74lu6KfSVK7KaWrcgYPAVtA0_D3RDf0UmsJVOU2JO3AQ2Aqahr8nuqGf" +
      "TJO5KqfJcQcOAltB0_D3RLe-O3jen3DuysM0iSZx1du4AweBraBpaN3QT6SJXJXTxLgDB4GtoGn4e6Ib" +
      "-tf4M2ytpif5DEuvMV7LW8ALs_sM6553ek5xc602fIat7fj_hk-gCVzV1zQh7sBxz4eKB7Gt590B6xue" +
      "Raob-vE0nqtyGh934CCwFTQNf090sTvAc08LnPva0O_ZuTce6FV6lWtKkdmjqD6wFTQNrRv6cTSOq3Ia" +
      "F3fgILAVNA1_T3RDP5bGclVOY-MOHITb3o97shc81Q39GBrDVTmNiTtwENgKmoa_V3s-EPUFjabRXJXT" +
      "6LgDB4GtoGn4e6Ib-lE0iqtyGhV34CCwFTQNf090Qz-SRnJVTiPjDhwEtoKm4e-JbuhH0AiuymlE3IGD" +
      "wFbQNPw90Q19N3VzVU7dcQeOe_r_7nUneXfA-oZnkeqGfrjrhxeZQ8Md_nA5Dztbqb7r1N-hcv-Oh4YV" +
      "mUPDGEc2ovHTZtArUk2nVxhH1vn9o74oHrGV6rtO_eq97FxfNr8ghzKO1Px0V6ZU33XqaxrqXIeWfjF4" +
      "TUMZR2p-uitTCshLUk2nlxhHNqLx02bQi1JNpxeBl_FSzGbQEKmm0xDgZTyFPWkzOvY7YrBzHVziJq9p" +
      "MPAyXorZDBok1XQalMebnfZu11VeqEKl6eG_t_x8R5z4PNc6tVPffdJA1w3MvpaBebzZae92XaUHv3pt" +
      "Oj3bMvMZqTYnj7fm0YlDT7s6QKrJHJDHmzrFt7PvT9UceqoVTiusZh5U8n7ScCr5t6z0RAvMJ1ph5e67" +
      "-ng7Gv-Lk_2e4oBOd3NKLx_-Hm10ob_XfKxaE60nMz1asdOj1kz9K3bqb83Ur2KnfqXz2BLqQX7-AyII" +
      "f9U"
    )
    override val proGotoTable: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJzt3MsrRFEAx_GvR8pSUfIqEgsbhMgkC-Wx8VxKImUhbKwQySMkjwgr-UuZLCZCwpnzm7n396l765yp" +
      "8_vNrZmme0_DMyUvMpRRqktXojx73KlbxEaFukHaUCnOb-Q2e77JjZuipjfETLPQqBdm11FFDdW6BmaW" +
      "HNSqG5hZPLTQHHC183BrJRtnLNLKgrDBCcfsckQH-2ywk53ZZp1VloSd2oTZ7bpss_xilmHmmGDkw-zA" +
      "23k8Nx6L3Sst6Kbz01yXoonlC330fDnfG7uJKdCvbpBsZBh6NxrUNTErRsz4F6BpMapuYGa_wTST3742" +
      "FbOJWfFhWX1n3ew_mFc_rzKz4seKv0nMwmLNn6r0YrMQdu-kB1vqBmZm9jP2CmmPaxpwkL6rzWH63rPF" +
      "wGmh7dO3ELjgOtBKV2HWiYVL360w-ysehdn3wuwH5X91WBLxpG5glhSvfwmB-g"
    )
    override val proReductionSymbols: Array[Short] = prosiak.runtime.Util.decodeShorts(
      "eJwtj4kOgjAUBEfFE-8DFRVQPMBbFM___y-Xhkxmt31tmpQCRTIrlGWNKgNafMTL5Fv95Wd86qSpOx3h" +
      "sGEtt2JGylXcOHAWF3VCzJ2HOlGn7DSL2RtikYqjOGke6YWIkFWOw5ihWS3zSZjvFnj4BMbAdIbHFJe5" +
      "wWXCSLbp0lP2lbb-ZNOgLsESJaw_OFEPbg"
    )
    override val proReductionSizes: Array[Byte] = prosiak.runtime.Util.decodeBytes(
      "eJw1jQsKADAIQv2M3f_I02Jh4DMqQBqBv4JyIiKOZkdti2CS0GhT2QOe3Syu743Sopv4Evd_OOThAyk8" +
      "ALw"
    )
    override val proTokenNames: Array[String] = prosiak.runtime.Util.decodeTokenNames(
      "%eof\n\"!\"\n\"%%lexis\"\n\"%%syntax\"\n\"%Any\"\n\"%Char\"\n\"%String\"\n\"%Void\"\n\"%discard\"\n\"%do\"\n\"%emit\"\n\"%eof\"\n\"%error\"\n\"%gosub\"\n\"%goto\"\n\"%halt\"\n\"%keyword\"\n\"%return\"\n\"%start\"\n\"%token\"\n\"%yield\"\n\"&\"\n\"(\"\n\")\"\n\"*\"\n\"+\"\n\",\"\n\"->\"\n\"..\"\n\"/\"\n\":\"\n\"<\"\n\"=\"\n\">\"\n\"?\"\n\"[\"\n\"\\\\\"\n\"]\"\n\"^\"\n\"_\"\n\"|\"\n#charSet\n#wallKind\n#char\n#word\n#hash\n#number\n#string\n#wallLine\n#codeFrag\n#LHS\n#CASE_INSENSITIVE\n#CODE_FRAGS"
    )
  }
}

class Prosiak(tokenQueueSize: Int = 128, errorLogSize: Int = 100) extends prosiak.runtime.Combine[Root] {
  override val errorLog: prosiak.runtime.ErrorLog = new prosiak.runtime.ErrorLog(errorLogSize)
  override val parser: CustomParser = new CustomParser(errorLog)
  override val tokenQueue: prosiak.runtime.TokenQueue = new prosiak.runtime.TokenQueue(parser, tokenQueueSize)
  override val lexer: CustomLexer = new CustomLexer(tokenQueue, errorLog)

  final class CustomLexer(_tokenQueue: prosiak.runtime.TokenQueue, _errorLog: prosiak.runtime.ErrorLog) extends prosiak.runtime.Felix(_tokenQueue, _errorLog) {
    override val proActionTable = Prosiak.LexerBlueprint.proActionTable
    override val proStateTable = Prosiak.LexerBlueprint.proStateTable
    override val proFastCharClass = Prosiak.LexerBlueprint.proFastCharClass
    override val proSlowCharClassBST = Prosiak.LexerBlueprint.proSlowCharClassBST
    override val proSlowCharClassLUT = Prosiak.LexerBlueprint.proSlowCharClassLUT

    //// {{ ----- Registers -----
    var proR00: String = "";
    var proR01: String = "";
    var proR02: String = "";
    var proR03: String = "";
    var proR04: String = "";
    var proR05: String = "";
    var proR06: String = "";
    var proR07: Int = null.asInstanceOf[Int];
    var proR08: String = "";
    var proR09: WallKind = null.asInstanceOf[WallKind];
    var proR10: WallKind = null.asInstanceOf[WallKind];
    var proR11: WallKind = null.asInstanceOf[WallKind];
    var proR12: WallKind = null.asInstanceOf[WallKind];
    var proR13: Char = '\u0000';
    var proR14: Char = '\u0000';
    var proR15: Char = '\u0000';
    var proR16: Char = '\u0000';
    var proR17: Char = '\u0000';
    var proR18: Char = '\u0000';
    var proR19: String = "";
    var proR20: Char = '\u0000';
    var proR21: String = "";
    var proR22: Char = '\u0000';
    var proR23: Char = '\u0000';
    var proR24: Char = '\u0000';
    var proR25: Char = '\u0000';
    var proR26: Char = '\u0000';
    var proR27: Char = '\u0000';
    var proR28: Char = '\u0000';
    var proR29: Char = '\u0000';
    var proR30: Char = '\u0000';
    var proR31: Char = '\u0000';
    var proR32: Char = '\u0000';
    var proR33: String = "";
    var proR34: Char = '\u0000';
    var proR35: String = "";
    var proR36: Char = '\u0000';
    var proR37: Char = '\u0000';
    var proR38: Char = '\u0000';
    var proR39: String = "";
    var proR40: Int = null.asInstanceOf[Int];
    var proR41: String = "";
    var proR42: Int = null.asInstanceOf[Int];
    var proR43: String = "";
    var proR44: Int = null.asInstanceOf[Int];
    var proR45: String = "";
    var proR46: String = "";
    var proR47: String = "";
    var proR48: String = "";
    var proR49: Int = null.asInstanceOf[Int];
    var proR50: String = "";
    var proR51: Int = null.asInstanceOf[Int];
    var proR52: String = "";
    var proR53: Int = null.asInstanceOf[Int];
    var proR54: String = "";
    var proR55: String = "";
    var proR56: String = "";
    var proR57: String = "";
    var proR58: String = "";
    var proS00s: Int = 0;
    var proS00e: Int = 0;
    var proS01s: Int = 0;
    var proS01e: Int = 0;
    var proS02s: Int = 0;
    var proS02e: Int = 0;
    var proS03s: Int = 0;
    var proS03e: Int = 0;
    var proS04s: Int = 0;
    var proS04e: Int = 0;
    var proS05s: Int = 0;
    var proS05e: Int = 0;
    var proS06s: Int = 0;
    var proS06e: Int = 0;
    var proS07s: Int = 0;
    var proS07e: Int = 0;
    var proS08s: Int = 0;
    var proS08e: Int = 0;
    var proS09s: Int = 0;
    var proS09e: Int = 0;
    var proS10s: Int = 0;
    var proS10e: Int = 0;
    var proS11s: Int = 0;
    var proS11e: Int = 0;
    var proS12s: Int = 0;
    var proS12e: Int = 0;
    var proS13s: Int = 0;
    var proS13e: Int = 0;
    var proS14s: Int = 0;
    var proS14e: Int = 0;
    var proS15s: Int = 0;
    var proS15e: Int = 0;
    var proS16s: Int = 0;
    var proS16e: Int = 0;
    var proS17s: Int = 0;
    var proS17e: Int = 0;
    var proS18s: Int = 0;
    var proS18e: Int = 0;
    var proS19s: Int = 0;
    var proS19e: Int = 0;
    var proS20s: Int = 0;
    var proS20e: Int = 0;
    var proS21s: Int = 0;
    var proS21e: Int = 0;
    var proS22s: Int = 0;
    var proS22e: Int = 0;
    var proS23s: Int = 0;
    var proS23e: Int = 0;
    var proS24s: Int = 0;
    var proS24e: Int = 0;
    var proS25s: Int = 0;
    var proS25e: Int = 0;
    var proB00: Int = 0;
    var proB01: Int = 0;
    //// }} ----- Registers -----

    //// {{ ----- User Code -----
    val strbuf = new StringBuilder
    def strDone() = { val x = strbuf.toString(); strbuf.clear(); x }
    //// }} ----- User Code -----

    protected final override def proInnerLoop(): Unit = {
      val proLastState = proState
      val proIndex = proLastState * 64 + proCharClass
      val proAction = proActionTable(proIndex)
      this.proState = proStateTable(proIndex)

      (proAction: @scala.annotation.switch) match {
        case 0 => {
          proProceed();
        }
        case 1 => {
        }
        case 2 => {
          proAccept();
        }
        case 3 => {
          proProceed();
          proAccept();
        }
        case 4 => {
          proProceed();
          proAccept();
        }
        case 5 => {
          proProceed();
          proEmitToken[String](1, "!");
          proAccept();
        }
        case 6 => {
          proProceed();
          proEmitToken[String](21, "&");
          proAccept();
        }
        case 7 => {
          proProceed();
          proEmitToken[Boolean](41, false);
          proAccept();
        }
        case 8 => {
          proProceed();
          proEmitToken[String](22, "(");
          proAccept();
        }
        case 9 => {
          proProceed();
          proEmitToken[String](23, ")");
          proAccept();
        }
        case 10 => {
          proProceed();
          proEmitToken[String](24, "*");
          proAccept();
        }
        case 11 => {
          proProceed();
          proEmitToken[String](25, "+");
          proAccept();
        }
        case 12 => {
          proProceed();
          proEmitToken[String](26, ",");
          proAccept();
        }
        case 13 => {
          proProceed();
          proEmitToken[String](29, "/");
          proAccept();
        }
        case 14 => {
          proS05s = proSliceStart();
          proProceed();
          proCut();
        }
        case 15 => {
          proProceed();
          proEmitToken[String](30, ":");
          proAccept();
        }
        case 16 => {
          proProceed();
          proEmitToken[String](31, "<");
          proAccept();
        }
        case 17 => {
          proProceed();
          proEmitToken[String](32, "=");
          proAccept();
        }
        case 18 => {
          proProceed();
          proEmitToken[String](33, ">");
          proAccept();
        }
        case 19 => {
          proProceed();
          proEmitToken[String](34, "?");
          proAccept();
        }
        case 20 => {
          proS02s = proSliceStart();
          proS01s = proSliceStart();
          proProceed();
          proCut();
        }
        case 21 => {
          proProceed();
          proEmitToken[String](35, "[");
          proAccept();
        }
        case 22 => {
          proProceed();
          proEmitToken[String](36, "\\");
          proAccept();
        }
        case 23 => {
          proProceed();
          proEmitToken[String](37, "]");
          proAccept();
        }
        case 24 => {
          proProceed();
          proEmitToken[String](38, "^");
          proAccept();
        }
        case 25 => {
          proProceed();
          proEmitToken[Unit](52, ());
          proAccept();
        }
        case 26 => {
          proProceed();
          proEmitToken[String](40, "|");
          proAccept();
        }
        case 27 => {
          proEmitExpectedError("~'@ ` } <?>'");
          proAccept();
        }
        case 28 => {
          proProceed();
          proEmitToken[Boolean](41, true);
          proAccept();
        }
        case 29 => {
          proEmitExpectedError("'\\''");
          proAccept();
        }
        case 30 => {
          proS01e = proSliceEnd();
          proB00 = proMark();
          proProceed();
        }
        case 31 => {
          proProceed();
          proCut();
        }
        case 32 => {
          proS01e = proSliceEnd();
          proB00 = proMark();
          proBacktrackToMarker(proB00);
          proR01 = proCaptureSlice(proS01s, proS01e);
          proEmitToken[Unit](50, ());
          proEmitToken[String](44, proR01);
          proAccept();
        }
        case 33 => {
          proBacktrack();
          proEmitToken[String](39, "_");
          proAccept();
        }
        case 34 => {
          proBacktrackToMarker(proB00);
          proR01 = proCaptureSlice(proS01s, proS01e);
          proEmitToken[Unit](50, ());
          proEmitToken[String](44, proR01);
          proAccept();
        }
        case 35 => {
          proBacktrack();
          proS02e = proSliceEnd();
          proR02 = proCaptureSlice(proS02s, proS02e);
          proEmitToken[String](44, proR02);
          proAccept();
        }
        case 36 => {
          proBacktrack();
          proAccept();
        }
        case 37 => {
          proBacktrack();
          proS05e = proSliceEnd();
          proR05 = proCaptureSlice(proS05s, proS05e);
          proEmitToken[Int](46, Integer.parseInt(proR05, 10));
          proAccept();
        }
        case 38 => {
          proS06s = proSliceStart();
          proProceed();
          proCut();
        }
        case 39 => {
          proBacktrack();
          proS06e = proSliceEnd();
          proR06 = proCaptureSlice(proS06s, proS06e);
          proEmitToken[Int](46, Integer.parseInt(proR06, 16));
          proAccept();
        }
        case 40 => {
          proProceed();
          proEmitToken[String](28, "..");
          proAccept();
        }
        case 41 => {
          proEmitExpectedError("'.'");
          proAccept();
        }
        case 42 => {
          proProceed();
          proEmitToken[String](27, "->");
          proAccept();
        }
        case 43 => {
          proEmitExpectedError("'>'");
          proAccept();
        }
        case 44 => {
          proR38 = proCaptureChar();
          proR25 = proR38;
          proProceed();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 45 => {
          proR38 = proCaptureChar();
          proR25 = proR38;
          proProceed();
          proCut();
        }
        case 46 => {
          proEmitExpectedError("~'%eof'");
          proAccept();
        }
        case 47 => {
          proR37 = proCaptureChar();
          proR36 = proR37;
          proR27 = proR36;
          proR26 = proR27;
          proR25 = proR26;
          proProceed();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 48 => {
          proR28 = proCaptureChar();
          proR27 = proR28;
          proR26 = proR27;
          proR25 = proR26;
          proProceed();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 49 => {
          proR29 = ' ';
          proR27 = proR29;
          proR26 = proR27;
          proR25 = proR26;
          proProceed();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 50 => {
          proR31 = proCaptureChar();
          proR30 = "\b\f_\n\r\t".apply((proR31.toInt - 96) >>> 2);
          proR27 = proR30;
          proR26 = proR27;
          proR25 = proR26;
          proProceed();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 51 => {
          proS10s = proSliceStart();
          proProceed();
        }
        case 52 => {
          proEmitExpectedError("'0..9 A..F a..f'");
          proAccept();
        }
        case 53 => {
          proProceed();
          proS10e = proSliceEnd();
          proR33 = proCaptureSlice(proS10s, proS10e);
          proR32 = Integer.parseInt(proR33, 16).toChar;
          proR27 = proR32;
          proR26 = proR27;
          proR25 = proR26;
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 54 => {
          proS11s = proSliceStart();
          proProceed();
        }
        case 55 => {
          proProceed();
          proS11e = proSliceEnd();
          proR35 = proCaptureSlice(proS11s, proS11e);
          proR34 = Integer.parseInt(proR35, 16).toChar;
          proR27 = proR34;
          proR26 = proR27;
          proR25 = proR26;
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 56 => {
          proBacktrack();
          proEmitToken[Char](43, proR25);
          proAccept();
        }
        case 57 => {
          proProceed();
          proEmitToken[Unit](51, ());
          proAccept();
        }
        case 58 => {
          proS07s = proSliceStart();
          proProceed();
          proCut();
        }
        case 59 => {
          proS00s = proSliceStart();
          proProceed();
          proCut();
        }
        case 60 => {
          proEmitExpectedError("'0..9 A..Z a..z \" % _'");
          proAccept();
        }
        case 61 => {
          proBacktrack();
          proS00e = proSliceEnd();
          proR00 = proCaptureSlice(proS00s, proS00e);
          proEmitError(s"Invalid keyword: %${proR00}");
          proAccept();
        }
        case 62 => {
          proBacktrack();
          proEmitToken[String](20, "%yield");
          proAccept();
        }
        case 63 => {
          proBacktrack();
          proEmitToken[String](19, "%token");
          proAccept();
        }
        case 64 => {
          proBacktrack();
          proEmitToken[String](18, "%start");
          proAccept();
        }
        case 65 => {
          proBacktrack();
          proEmitToken[String](17, "%return");
          proAccept();
        }
        case 66 => {
          proBacktrack();
          proEmitToken[String](16, "%keyword");
          proAccept();
        }
        case 67 => {
          proBacktrack();
          proEmitToken[String](15, "%halt");
          proAccept();
        }
        case 68 => {
          proBacktrack();
          proEmitToken[String](14, "%goto");
          proAccept();
        }
        case 69 => {
          proBacktrack();
          proEmitToken[String](13, "%gosub");
          proAccept();
        }
        case 70 => {
          proBacktrack();
          proEmitToken[String](12, "%error");
          proAccept();
        }
        case 71 => {
          proBacktrack();
          proEmitToken[String](11, "%eof");
          proAccept();
        }
        case 72 => {
          proBacktrack();
          proEmitToken[String](10, "%emit");
          proAccept();
        }
        case 73 => {
          proBacktrack();
          proEmitToken[String](9, "%do");
          proAccept();
        }
        case 74 => {
          proBacktrack();
          proEmitToken[String](8, "%discard");
          proAccept();
        }
        case 75 => {
          proBacktrack();
          proEmitToken[String](7, "%Void");
          proAccept();
        }
        case 76 => {
          proBacktrack();
          proEmitToken[String](6, "%String");
          proAccept();
        }
        case 77 => {
          proBacktrack();
          proEmitToken[String](5, "%Char");
          proAccept();
        }
        case 78 => {
          proBacktrack();
          proEmitToken[String](4, "%Any");
          proAccept();
        }
        case 79 => {
          proBacktrack();
          proS07e = proSliceEnd();
          proR08 = proCaptureSlice(proS07s, proS07e);
          proR07 = Integer.parseInt(proR08, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgHole(proR07));
          proAccept();
        }
        case 80 => {
          proEmitExpectedError("'h l s'");
          proAccept();
        }
        case 81 => {
          proEmitExpectedError("'y'");
          proAccept();
        }
        case 82 => {
          proEmitExpectedError("'n'");
          proAccept();
        }
        case 83 => {
          proEmitExpectedError("'t'");
          proAccept();
        }
        case 84 => {
          proEmitExpectedError("'a'");
          proAccept();
        }
        case 85 => {
          proEmitExpectedError("'x'");
          proAccept();
        }
        case 86 => {
          proProceed();
          proEmitToken[String](3, "%%syntax");
          proAccept();
        }
        case 87 => {
          proEmitExpectedError("'\\t \\n \\r \\_ -'");
          proAccept();
        }
        case 88 => {
          proEmitExpectedError("'b'");
          proAccept();
        }
        case 89 => {
          proEmitExpectedError("'o'");
          proAccept();
        }
        case 90 => {
          proEmitExpectedError("'d'");
          proAccept();
        }
        case 91 => {
          proR12 = WallKind.BodySyntactical;
          proR09 = proR12;
          proProceed();
        }
        case 92 => {
          proEmitExpectedError("'\\t \\n \\r \\_'");
          proAccept();
        }
        case 93 => {
          proBacktrack();
          proEmitToken[String](3, "%%syntax");
          proAccept();
        }
        case 94 => {
          proEmitExpectedError("'e'");
          proAccept();
        }
        case 95 => {
          proEmitExpectedError("'i'");
          proAccept();
        }
        case 96 => {
          proEmitExpectedError("'s'");
          proAccept();
        }
        case 97 => {
          proProceed();
          proEmitToken[String](2, "%%lexis");
          proAccept();
        }
        case 98 => {
          proR11 = WallKind.BodyLexical;
          proR09 = proR11;
          proProceed();
        }
        case 99 => {
          proBacktrack();
          proEmitToken[String](2, "%%lexis");
          proAccept();
        }
        case 100 => {
          proR10 = WallKind.Header;
          proR09 = proR10;
          proProceed();
        }
        case 101 => {
          proEmitExpectedError("'r'");
          proAccept();
        }
        case 102 => {
          proProceed();
          proEmitToken[WallKind](42, proR09);
          proAccept();
        }
        case 103 => {
          proBacktrack();
          proEmitToken[WallKind](42, proR09);
          proAccept();
        }
        case 104 => {
          proS12s = proSliceStart();
          proProceed();
        }
        case 105 => {
          proProceed();
          proEmitToken[String](48, "");
          proAccept();
        }
        case 106 => {
          proS12s = proSliceStart();
          proProceed();
          proCut();
        }
        case 107 => {
          proS12e = proSliceEnd();
          proProceed();
          proCut();
        }
        case 108 => {
          proBacktrack();
          proEmitToken[String](48, "");
          proAccept();
        }
        case 109 => {
          proS12e = proSliceEnd();
          proProceed();
          proR39 = proCaptureSlice(proS12s, proS12e);
          proEmitToken[String](48, proR39);
          proAccept();
        }
        case 110 => {
          proBacktrack();
          proR39 = proCaptureSlice(proS12s, proS12e);
          proEmitToken[String](48, proR39);
          proAccept();
        }
        case 111 => {
          proEmitExpectedError("'{'");
          proAccept();
        }
        case 112 => {
          proS16s = proSliceStart();
          proS17s = proSliceStart();
          proProceed();
          proCut();
        }
        case 113 => {
          proS18s = proSliceStart();
          proProceed();
          proCut();
        }
        case 114 => {
          proS17s = proSliceStart();
          proProceed();
          proS17e = proSliceEnd();
          proR47 = proCaptureSlice(proS17s, proS17e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR47));
          proPushState(proLastState);
          proAccept();
        }
        case 115 => {
          proBacktrack();
          proS16s = proSliceStart();
          proS16e = proSliceEnd();
          proR46 = proCaptureSlice(proS16s, proS16e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR46));
          proAccept();
        }
        case 116 => {
          proS13s = proSliceStart();
          proProceed();
          proCut();
        }
        case 117 => {
          proBacktrack();
          proS18e = proSliceEnd();
          proR48 = proCaptureSlice(proS18s, proS18e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR48));
          proAccept();
        }
        case 118 => {
          proS14s = proSliceStart();
          proProceed();
          proCut();
        }
        case 119 => {
          proBacktrack();
          proEmitToken[CodeFrag](49, CodeFrag.Start);
          proAccept();
        }
        case 120 => {
          proBacktrack();
          proS14e = proSliceEnd();
          proR43 = proCaptureSlice(proS14s, proS14e);
          proR42 = Integer.parseInt(proR43, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgStart(proR42));
          proAccept();
        }
        case 121 => {
          proS15s = proSliceStart();
          proProceed();
          proCut();
        }
        case 122 => {
          proBacktrack();
          proEmitToken[CodeFrag](49, CodeFrag.End);
          proAccept();
        }
        case 123 => {
          proBacktrack();
          proS15e = proSliceEnd();
          proR45 = proCaptureSlice(proS15s, proS15e);
          proR44 = Integer.parseInt(proR45, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgEnd(proR44));
          proAccept();
        }
        case 124 => {
          proBacktrack();
          proS13e = proSliceEnd();
          proR41 = proCaptureSlice(proS13s, proS13e);
          proR40 = Integer.parseInt(proR41, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgHole(proR40));
          proAccept();
        }
        case 125 => {
          proProceed();
          proS17e = proSliceEnd();
          proR47 = proCaptureSlice(proS17s, proS17e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR47));
          proPushState(proLastState);
          proAccept();
        }
        case 126 => {
          proBacktrack();
          proS16e = proSliceEnd();
          proR46 = proCaptureSlice(proS16s, proS16e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR46));
          proAccept();
        }
        case 127 => {
          proS22s = proSliceStart();
          proS23s = proSliceStart();
          proProceed();
          proCut();
        }
        case 128 => {
          proS24s = proSliceStart();
          proProceed();
          proCut();
        }
        case 129 => {
          proS23s = proSliceStart();
          proProceed();
          proS23e = proSliceEnd();
          proR56 = proCaptureSlice(proS23s, proS23e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR56));
          proPushState(proLastState);
          proAccept();
        }
        case 130 => {
          proS25s = proSliceStart();
          proProceed();
          proS25e = proSliceEnd();
          proR58 = proCaptureSlice(proS25s, proS25e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR58));
          proPopState();
          proAccept();
        }
        case 131 => {
          proBacktrack();
          proS22s = proSliceStart();
          proS22e = proSliceEnd();
          proR55 = proCaptureSlice(proS22s, proS22e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR55));
          proAccept();
        }
        case 132 => {
          proS19s = proSliceStart();
          proProceed();
          proCut();
        }
        case 133 => {
          proBacktrack();
          proS24e = proSliceEnd();
          proR57 = proCaptureSlice(proS24s, proS24e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR57));
          proAccept();
        }
        case 134 => {
          proS20s = proSliceStart();
          proProceed();
          proCut();
        }
        case 135 => {
          proBacktrack();
          proS20e = proSliceEnd();
          proR52 = proCaptureSlice(proS20s, proS20e);
          proR51 = Integer.parseInt(proR52, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgStart(proR51));
          proAccept();
        }
        case 136 => {
          proS21s = proSliceStart();
          proProceed();
          proCut();
        }
        case 137 => {
          proBacktrack();
          proS21e = proSliceEnd();
          proR54 = proCaptureSlice(proS21s, proS21e);
          proR53 = Integer.parseInt(proR54, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgEnd(proR53));
          proAccept();
        }
        case 138 => {
          proBacktrack();
          proS19e = proSliceEnd();
          proR50 = proCaptureSlice(proS19s, proS19e);
          proR49 = Integer.parseInt(proR50, 10);
          proEmitToken[CodeFrag](49, CodeFrag.ArgHole(proR49));
          proAccept();
        }
        case 139 => {
          proProceed();
          proS23e = proSliceEnd();
          proR56 = proCaptureSlice(proS23s, proS23e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR56));
          proPushState(proLastState);
          proAccept();
        }
        case 140 => {
          proBacktrack();
          proS22e = proSliceEnd();
          proR55 = proCaptureSlice(proS22s, proS22e);
          proEmitToken[CodeFrag](49, CodeFrag.RawText(proR55));
          proAccept();
        }
        case 141 => {
          proS04s = proSliceStart();
          proS03s = proSliceStart();
          proProceed();
          proCut();
        }
        case 142 => {
          proEmitExpectedError("'A..Z a..z _'");
          proAccept();
        }
        case 143 => {
          proS03e = proSliceEnd();
          proB01 = proMark();
          proProceed();
        }
        case 144 => {
          proS03e = proSliceEnd();
          proB01 = proMark();
          proBacktrackToMarker(proB01);
          proR03 = proCaptureSlice(proS03s, proS03e);
          proEmitToken[Unit](50, ());
          proEmitToken[String](45, proR03);
          proAccept();
        }
        case 145 => {
          proBacktrack();
          proS04e = proSliceEnd();
          proR04 = proCaptureSlice(proS04s, proS04e);
          proEmitToken[String](45, proR04);
          proAccept();
        }
        case 146 => {
          proBacktrackToMarker(proB01);
          proR03 = proCaptureSlice(proS03s, proS03e);
          proEmitToken[Unit](50, ());
          proEmitToken[String](45, proR03);
          proAccept();
        }
        case 147 => {
          proR24 = proCaptureChar();
          proProceed();
          strbuf += proR24
          proAccept();
        }
        case 148 => {
          proProceed();
          proEmitToken[String](47, strDone());
          proAccept();
        }
        case 149 => {
          proBacktrack();
          proEmitError("Unterminated string");
          proEmitToken[String](47, strDone());
          proAccept();
        }
        case 150 => {
          proR23 = proCaptureChar();
          proR22 = proR23;
          proR13 = proR22;
          proProceed();
          strbuf += proR13
          proAccept();
        }
        case 151 => {
          proR14 = proCaptureChar();
          proR13 = proR14;
          proProceed();
          strbuf += proR13
          proAccept();
        }
        case 152 => {
          proR15 = ' ';
          proR13 = proR15;
          proProceed();
          strbuf += proR13
          proAccept();
        }
        case 153 => {
          proR17 = proCaptureChar();
          proR16 = "\b\f_\n\r\t".apply((proR17.toInt - 96) >>> 2);
          proR13 = proR16;
          proProceed();
          strbuf += proR13
          proAccept();
        }
        case 154 => {
          proS08s = proSliceStart();
          proProceed();
        }
        case 155 => {
          proProceed();
          proS08e = proSliceEnd();
          proR19 = proCaptureSlice(proS08s, proS08e);
          proR18 = Integer.parseInt(proR19, 16).toChar;
          proR13 = proR18;
          strbuf += proR13
          proAccept();
        }
        case 156 => {
          proS09s = proSliceStart();
          proProceed();
        }
        case 157 => {
          proProceed();
          proS09e = proSliceEnd();
          proR21 = proCaptureSlice(proS09s, proS09e);
          proR20 = Integer.parseInt(proR21, 16).toChar;
          proR13 = proR20;
          strbuf += proR13
          proAccept();
        }
      }
    }
  }

  final class CustomParser(_errorLog: prosiak.runtime.ErrorLog) extends prosiak.runtime.Larry(_errorLog) {
    final val proActionStride: Int = Prosiak.ParserBlueprint.proActionStride
    final val proGotoStride: Int = Prosiak.ParserBlueprint.proGotoStride
    final val proActionTable: Array[Short] = Prosiak.ParserBlueprint.proActionTable
    final val proGotoTable: Array[Short] = Prosiak.ParserBlueprint.proGotoTable
    final val proReductionSymbols: Array[Short] = Prosiak.ParserBlueprint.proReductionSymbols
    final val proReductionSizes: Array[Byte] = Prosiak.ParserBlueprint.proReductionSizes
    final val proTokenNames: Array[String] = Prosiak.ParserBlueprint.proTokenNames

    //// {{ ----- User Code -----
    var locator: SrcLoc.Locator = null
    def sl0 = locator.make(proStart, proEnd)
    def sl1(i: Int) = locator.make(proArgStart(i), proArgEnd(i))
    def many(args: Vector[Expr], cons: Vector[Expr] => Expr): Expr = {
      if args.size == 1 then args.head else cons(args)
    }
    //// }} ----- User Code -----

    final override def proInvokeReductor(which: Int): Any = (which: @scala.annotation.switch) match {
      case 0 => {
        return Vector()
      }
      case 1 => {
        return Vector()
      }
      case 2 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 3 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 4 => {
        return Vector()
      }
      case 5 => {
        return Wall(proArg(0).asInstanceOf[WallKind], proArg(1).asInstanceOf[Vector[String]])
      }
      case 6 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 7 => {
        return Vector()
      }
      case 8 => {
        return Stage.Lexical.raw(proArg(1).asInstanceOf[Vector[Defn]])
      }
      case 9 => {
        return false
      }
      case 10 => {
        return TokenDefn(proArg(0).asInstanceOf[String], None, sl1(0))
      }
      case 11 => {
        return Type.Char
      }
      case 12 => {
        return Type.Void
      }
      case 13 => {
        return proArg(0)
      }
      case 14 => {
        return Type.Top
      }
      case 15 => {
        return Type.String
      }
      case 16 => {
        return Type.fromString(proArg(0).asInstanceOf[Code].justText)
      }
      case 17 => {
        return proArg(0)
      }
      case 18 => {
        return Code(proArg(0).asInstanceOf[CodeFrag])
      }
      case 19 => {
        return Vector()
      }
      case 20 => {
        return Code(CodeFrag.joinAdjacentRawTexts(proArg(1).asInstanceOf[Vector[CodeFrag]]))
      }
      case 21 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 22 => {
        return proArg(1)
      }
      case 23 => {
        return TokenDefn(proArg(1).asInstanceOf[String], Some(proArg(2).asInstanceOf[Type]), sl1(1))
      }
      case 24 => {
        return proArg(1)
      }
      case 25 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 26 => {
        return None
      }
      case 27 => {
        return Some(proArg(0))
      }
      case 28 => {
        return ()
      }
      case 29 => {
        return Vector()
      }
      case 30 => {
        return CharSet(proArg(1).asInstanceOf[Vector[CharSetItem]], negated = proArg(0).asInstanceOf[Boolean], sl0)
      }
      case 31 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 32 => {
        return CharSetItem.One(proArg(0).asInstanceOf[Char].toCodePoint)
      }
      case 33 => {
        return CharSetItem.Range(proArg(0).asInstanceOf[Char].toCodePoint, proArg(2).asInstanceOf[Char].toCodePoint)
      }
      case 34 => {
        return proArg(0)
      }
      case 35 => {
        return Jump.GoSub(proArg(1).asInstanceOf[String])
      }
      case 36 => {
        return None
      }
      case 37 => {
        return Some(proArg(0))
      }
      case 38 => {
        return proArg(0)
      }
      case 39 => {
        return Emitter.Nameless(proArg(1).asInstanceOf[Option[Code]])
      }
      case 40 => {
        return None
      }
      case 41 => {
        return Some(proArg(0))
      }
      case 42 => {
        return proArg(0)
      }
      case 43 => {
        return Emitter.Hashtag(proArg(1).asInstanceOf[String], proArg(2).asInstanceOf[Option[Code]]) 
      }
      case 44 => {
        return Mutator.Perform(proArg(1).asInstanceOf[Code]) 
      }
      case 45 => {
        return ActionFrag.JustMutator(proArg(0).asInstanceOf[Mutator])
      }
      case 46 => {
        return None
      }
      case 47 => {
        return proArg(0)
      }
      case 48 => {
        return Mutator.RaiseError(proArg(1).asInstanceOf[Option[Code]]) 
      }
      case 49 => {
        return Mutator.RaiseError(proArg(1).asInstanceOf[String]) 
      }
      case 50 => {
        return Some(proArg(0))
      }
      case 51 => {
        return Jump.Halt
      }
      case 52 => {
        return Action(proArg(0).asInstanceOf[Vector[ActionFrag]], 0)
      }
      case 53 => {
        return Emitter.Keyword(proArg(1).asInstanceOf[String]) 
      }
      case 54 => {
        return ActionFrag.JustEmitter(proArg(0).asInstanceOf[Emitter])
      }
      case 55 => {
        return Transformer.Discard
      }
      case 56 => {
        return Transformer.Invoke(proArg(1).asInstanceOf[Code])
      }
      case 57 => {
        return Transformer.Invoke(proArg(0).asInstanceOf[Code])
      }
      case 58 => {
        return ActionFrag.JustJump(proArg(0).asInstanceOf[Jump])
      }
      case 59 => {
        return ActionFrag.JustTransformer(proArg(0).asInstanceOf[Transformer])
      }
      case 60 => {
        return Jump.Return
      }
      case 61 => {
        return Jump.GoTo(proArg(1).asInstanceOf[String])
      }
      case 62 => {
        return None
      }
      case 63 => {
        return Some(proArg(0))
      }
      case 64 => {
        return proArg(0)
      }
      case 65 => {
        return Emitter.Hashtag(proArg(0).asInstanceOf[String], proArg(1).asInstanceOf[Option[Code]]) 
      }
      case 66 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(2)
      }
      case 67 => {
        return Arrow(proArg(0).asInstanceOf[Expr], proArg(2).asInstanceOf[Action], sl1(1))
      }
      case 68 => {
        return Vector(proArg(0))
      }
      case 69 => {
        return StrLit(proArg(1).asInstanceOf[String], caseSensitive = false, sl1(1))
      }
      case 70 => {
        return Eof(sl1(0))
      }
      case 71 => {
        return Keywords(sl1(0))
      }
      case 72 => {
        return SymRef.Plain(proArg(0).asInstanceOf[String], sl1(0))
      }
      case 73 => {
        return Decapture(proArg(1).asInstanceOf[Expr], sl0)
      }
      case 74 => {
        return ()
      }
      case 75 => {
        return ()
      }
      case 76 => {
        return proArg(0)
      }
      case 77 => {
        return Wildcard(sl1(0))
      }
      case 78 => {
        return proArg(0)
      }
      case 79 => {
        return Not(proArg(1).asInstanceOf[Expr], sl1(0))
      }
      case 80 => {
        return proArg(1)
      }
      case 81 => {
        return Jux(Vector(), sl0)
      }
      case 82 => {
        return proArg(0)
      }
      case 83 => {
        return StrLit(proArg(0).asInstanceOf[String], caseSensitive = true, sl1(0))
      }
      case 84 => {
        return SymRef.Hashtag(proArg(0).asInstanceOf[String], sl1(0))
      }
      case 85 => {
        return CaptureSlice(proArg(1).asInstanceOf[Expr], sl0)
      }
      case 86 => {
        return proArg(0)
      }
      case 87 => {
        return many(proArg(0).asInstanceOf[Vector[Expr]], Jux(_, sl0))
      }
      case 88 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 89 => {
        return Opt(proArg(0).asInstanceOf[Expr], sl1(1))
      }
      case 90 => {
        return Times.Between(0, proArg(1).asInstanceOf[Int])
      }
      case 91 => {
        return Rep(proArg(0).asInstanceOf[Expr], proArg(2).asInstanceOf[Times], sl1(2))
      }
      case 92 => {
        return Times.Exactly(proArg(0).asInstanceOf[Int])
      }
      case 93 => {
        return Times.AtLeast(proArg(0).asInstanceOf[Int])
      }
      case 94 => {
        return Times.Between(proArg(0).asInstanceOf[Int], proArg(2).asInstanceOf[Int])
      }
      case 95 => {
        return Rep(proArg(0).asInstanceOf[Expr], Times.AtLeast(1), sl1(1))
      }
      case 96 => {
        return Rep(proArg(0).asInstanceOf[Expr], Times.AtLeast(0), sl1(1))
      }
      case 97 => {
        return proArg(0)
      }
      case 98 => {
        return Vector(proArg(0))
      }
      case 99 => {
        return many(proArg(0).asInstanceOf[Vector[Expr]], And(_, sl0))
      }
      case 100 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(2)
      }
      case 101 => {
        return proArg(0)
      }
      case 102 => {
        return Lookahead(proArg(0).asInstanceOf[Expr], proArg(2).asInstanceOf[Expr], sl1(1))
      }
      case 103 => {
        return Sep(proArg(0).asInstanceOf[Expr], proArg(2).asInstanceOf[Expr], sl1(1))
      }
      case 104 => {
        return Vector(proArg(0))
      }
      case 105 => {
        return Vector(proArg(0))
      }
      case 106 => {
        return many(proArg(1).asInstanceOf[Vector[Expr]], Or(_, sl0))
      }
      case 107 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(2)
      }
      case 108 => {
        return RuleDefn(proArg(2).asInstanceOf[String], proArg(3).asInstanceOf[Option[Type]], proArg(0).asInstanceOf[Boolean], false, proArg(5).asInstanceOf[Expr], sl1(2))
      }
      case 109 => {
        return proArg(0)
      }
      case 110 => {
        return None
      }
      case 111 => {
        return RuleDefn(proArg(2).asInstanceOf[String], proArg(3).asInstanceOf[Option[Type]], proArg(0).asInstanceOf[Boolean], true,  proArg(5).asInstanceOf[Expr], sl1(2))
      }
      case 112 => {
        return proArg(0)
      }
      case 113 => {
        return Some(proArg(0))
      }
      case 114 => {
        return proArg(0)
      }
      case 115 => {
        return true
      }
      case 116 => {
        return proArg(0)
      }
      case 117 => {
        return Vector()
      }
      case 118 => {
        return Stage.Syntactical.raw(proArg(1).asInstanceOf[Vector[Defn]])
      }
      case 119 => {
        return proArg(0).asInstanceOf[Vector[Any]] :+ proArg(1)
      }
      case 120 => {
        return Root(
          lexicalStage = proArg(2).asInstanceOf[Stage],
          syntacticalStage = proArg(3).asInstanceOf[Stage],
          tokens = Vector(),
          configMods = proArg(0).asInstanceOf[Vector[ConfigMod]],
          walls = proArg(1).asInstanceOf[Vector[Wall]]
        )
      }
      case 121 => {
        return ConfigMod.Value.fromWord(proArg(0).asInstanceOf[String])
      }
      case 122 => {
        return ConfigMod.Value.JustString(proArg(0).asInstanceOf[String])
      }
      case 123 => {
        return ConfigMod(proArg(1).asInstanceOf[String], proArg(3).asInstanceOf[ConfigMod.Value])
      }
      case 124 => {
        return ConfigMod.Value.JustInt(proArg(0).asInstanceOf[Int])
      }
    }
  }
}
