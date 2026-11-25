package jp.ecom_plat.saigaitask.service.db;

import jakarta.annotation.Resource;
import jp.ecom_plat.saigaitask.entity.db.AimapquestionData;
import jp.ecom_plat.saigaitask.service.AbstractService;

@org.springframework.stereotype.Service
public class AimapquestionDataService extends AbstractService<AimapquestionData> {
    /* サービスクラス */
    AimapquestionData aimapquestionData = new AimapquestionData();

    /**
     * IDで検索
     * 
     * @param id
     * @return 検索結果
     */
    public AimapquestionData findById(Long id) {
        // 実装をここに記述する
        return select().id(id).getSingleResult();
    }

    // 進捗状況を設定する
    public AimapquestionData setProgress(int progress) {
        aimapquestionData.setProgress(progress);
        return aimapquestionData;
    }
}