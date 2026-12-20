package com.hieu.tuvung.service;

import com.hieu.tuvung.entity.*;
import com.hieu.tuvung.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/**
 * Tạo sẵn 48 từ mẫu (6 chủ đề × 8 từ) cho tài khoản mới.
 * Cách chọn: mỗi user có bản sao sổ từ riêng để tự sửa/xoá/đánh dấu
 * mà không ảnh hưởng người khác. Đơn giản và dễ hiểu cho người mới học.
 */
@Service
public class SeedService {
    private final WordRepository words;
    public SeedService(WordRepository words) { this.words = words; }

    // {chủ đề, từ, cách đọc, nghĩa, ví dụ Nhật, dịch ví dụ}
    private static final String[][] SAMPLE = {
        {"Quy trình phát triển","要件定義","ようけんていぎ","Định nghĩa yêu cầu","要件定義を今週中に終えます。","Tuần này sẽ xong phần định nghĩa yêu cầu."},
        {"Quy trình phát triển","進捗","しんちょく","Tiến độ","進捗を報告してください。","Hãy báo cáo tiến độ."},
        {"Quy trình phát triển","課題","かだい","Vấn đề, bài toán cần xử lý","課題を洗い出しましょう。","Hãy liệt kê các vấn đề."},
        {"Quy trình phát triển","納期","のうき","Hạn bàn giao","納期に間に合いますか。","Có kịp hạn bàn giao không?"},
        {"Quy trình phát triển","見積もり","みつもり","Ước lượng (công sức/chi phí)","工数を見積もります。","Tôi ước lượng công số."},
        {"Quy trình phát triển","仕様変更","しようへんこう","Thay đổi đặc tả","仕様変更が発生しました。","Đã phát sinh thay đổi đặc tả."},
        {"Quy trình phát triển","レビュー","れびゅー","Rà soát, review","コードレビューをお願いします。","Nhờ bạn review code."},
        {"Quy trình phát triển","リリース","りりーす","Phát hành, đưa lên production","明日リリースします。","Ngày mai sẽ release."},
        {"Thiết kế & đặc tả","設計書","せっけいしょ","Tài liệu thiết kế","設計書を確認しました。","Tôi đã kiểm tra tài liệu thiết kế."},
        {"Thiết kế & đặc tả","画面遷移","がめんせんい","Chuyển màn hình","画面遷移図を作成します。","Tôi tạo sơ đồ chuyển màn hình."},
        {"Thiết kế & đặc tả","データベース","でーたべーす","Cơ sở dữ liệu","データベースを設計します。","Tôi thiết kế cơ sở dữ liệu."},
        {"Thiết kế & đặc tả","権限","けんげん","Quyền hạn","管理者権限が必要です。","Cần quyền quản trị."},
        {"Thiết kế & đặc tả","入力チェック","にゅうりょくちぇっく","Kiểm tra dữ liệu nhập","入力チェックを実装しました。","Đã cài kiểm tra dữ liệu nhập."},
        {"Thiết kế & đặc tả","一覧画面","いちらんがめん","Màn hình danh sách","一覧画面に検索機能を追加します。","Thêm chức năng tìm kiếm vào màn hình danh sách."},
        {"Thiết kế & đặc tả","登録","とうろく","Đăng ký, thêm mới","新規登録が完了しました。","Đăng ký mới đã hoàn tất."},
        {"Thiết kế & đặc tả","削除","さくじょ","Xoá","データを削除してもいいですか。","Xoá dữ liệu có được không?"},
        {"Test & chất lượng","単体テスト","たんたいてすと","Kiểm thử đơn vị (unit test)","単体テストを作成します。","Tôi viết unit test."},
        {"Test & chất lượng","結合テスト","けつごうてすと","Kiểm thử tích hợp","結合テストで不具合が見つかりました。","Tìm thấy lỗi ở kiểm thử tích hợp."},
        {"Test & chất lượng","不具合","ふぐあい","Lỗi, sự cố (bug)","不具合を修正しました。","Đã sửa lỗi."},
        {"Test & chất lượng","再現","さいげん","Tái hiện (lỗi)","不具合が再現しません。","Lỗi không tái hiện được."},
        {"Test & chất lượng","テストケース","てすとけーす","Trường hợp kiểm thử","テストケースを100件作成しました。","Đã tạo 100 test case."},
        {"Test & chất lượng","期待値","きたいち","Giá trị kỳ vọng","期待値と実際の結果を比べます。","So sánh giá trị kỳ vọng với kết quả thực tế."},
        {"Test & chất lượng","品質","ひんしつ","Chất lượng","品質を担保します。","Đảm bảo chất lượng."},
        {"Test & chất lượng","障害","しょうがい","Sự cố hệ thống","障害が発生しています。","Đang xảy ra sự cố hệ thống."},
        {"Vận hành & bảo trì","運用","うんよう","Vận hành","運用手順書を更新します。","Cập nhật tài liệu vận hành."},
        {"Vận hành & bảo trì","保守","ほしゅ","Bảo trì","保守担当者に連絡します。","Liên hệ người phụ trách bảo trì."},
        {"Vận hành & bảo trì","監視","かんし","Giám sát","サーバーを監視しています。","Đang giám sát server."},
        {"Vận hành & bảo trì","復旧","ふっきゅう","Khôi phục (sau sự cố)","システムが復旧しました。","Hệ thống đã khôi phục."},
        {"Vận hành & bảo trì","バックアップ","ばっくあっぷ","Sao lưu","毎日バックアップを取ります。","Sao lưu mỗi ngày."},
        {"Vận hành & bảo trì","問い合わせ","といあわせ","Câu hỏi, liên hệ hỗ trợ","お客様から問い合わせがありました。","Có liên hệ từ khách hàng."},
        {"Vận hành & bảo trì","対応","たいおう","Xử lý, ứng phó","すぐに対応します。","Tôi xử lý ngay."},
        {"Vận hành & bảo trì","原因","げんいん","Nguyên nhân","原因を調査中です。","Đang điều tra nguyên nhân."},
        {"Họp & báo cáo","打ち合わせ","うちあわせ","Cuộc họp trao đổi","明日打ち合わせをしましょう。","Mai họp trao đổi nhé."},
        {"Họp & báo cáo","議事録","ぎじろく","Biên bản họp","議事録を共有します。","Tôi chia sẻ biên bản họp."},
        {"Họp & báo cáo","共有","きょうゆう","Chia sẻ","資料を共有してください。","Hãy chia sẻ tài liệu."},
        {"Họp & báo cáo","確認","かくにん","Xác nhận, kiểm tra","内容を確認しました。","Tôi đã xác nhận nội dung."},
        {"Họp & báo cáo","相談","そうだん","Tham khảo ý kiến, bàn bạc","少し相談してもいいですか。","Tôi bàn một chút được không?"},
        {"Họp & báo cáo","報告","ほうこく","Báo cáo","結果を報告します。","Tôi báo cáo kết quả."},
        {"Họp & báo cáo","調整","ちょうせい","Điều chỉnh, sắp xếp","日程を調整します。","Tôi sắp xếp lịch trình."},
        {"Họp & báo cáo","担当","たんとう","Phụ trách","私が担当します。","Tôi sẽ phụ trách."},
        {"Java & Spring","認証","にんしょう","Xác thực (authentication)","ログイン認証を実装します。","Cài xác thực đăng nhập."},
        {"Java & Spring","認可","にんか","Phân quyền (authorization)","認可の設定を確認します。","Kiểm tra cài đặt phân quyền."},
        {"Java & Spring","例外","れいがい","Ngoại lệ (exception)","例外が発生しました。","Đã xảy ra ngoại lệ."},
        {"Java & Spring","依存性注入","いぞんせいちゅうにゅう","Tiêm phụ thuộc (DI)","Springは依存性注入を使います。","Spring dùng tiêm phụ thuộc."},
        {"Java & Spring","継承","けいしょう","Kế thừa","このクラスは親クラスを継承します。","Class này kế thừa class cha."},
        {"Java & Spring","引数","ひきすう","Tham số, đối số","引数を渡してください。","Hãy truyền tham số."},
        {"Java & Spring","戻り値","もどりち","Giá trị trả về","戻り値を確認します。","Kiểm tra giá trị trả về."},
        {"Java & Spring","環境変数","かんきょうへんすう","Biến môi trường","環境変数を設定します。","Cài đặt biến môi trường."},
    };

    @Transactional
    public void seedFor(AppUser user) {
        List<Word> list = java.util.Arrays.stream(SAMPLE)
                .map(r -> new Word(user, r[1], r[2], r[3], r[4], r[5], r[0]))
                .toList();
        words.saveAll(list);
    }
}
