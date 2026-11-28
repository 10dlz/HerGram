/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

import xyz.dlz10.hergram.HerProfileCloud;

/**
 * Firebase RTDB Cloud Profile Studio: upload custom banner and choose dual-color gradient name.
 */
public class HerProfileCloudActivity extends UniversalFragment {

    private static final int REQ_PICK_BANNER = 7711;
    private static final int ID_UPLOAD_BANNER = 1;
    private static final int ID_CLEAR_BANNER = 2;
    private static final int ID_GRAD_BASE = 20;

    private static final Object[][] GRADIENTS = {
            {"HerMax Violet (по умолчанию)", 0xFFD0BCFF, 0xFF8E6FE6},
            {"Неоновый закат", 0xFFFF8AC6, 0xFFD0BCFF},
            {"Лаванда и океан", 0xFF9CD4FF, 0xFFB8A3FF},
            {"Кристалл изумруд", 0xFF8EF0CE, 0xFF7BB8FF},
            {"Убрать градиент имени", 0, 0}
    };

    private HerProfileCloud.UserRecord myRecord;

    @Override
    protected CharSequence getTitle() {
        return "Облачный профиль";
    }

    @Override
    public boolean onFragmentCreate() {
        long uid = UserConfig.getInstance(currentAccount).getClientUserId();
        HerProfileCloud.fetchUser(uid, rec -> {
            myRecord = rec;
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        return super.onFragmentCreate();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Шапка профиля в Firebase"));
        boolean hasBanner = myRecord != null && myRecord.banner != null;
        items.add(UItem.asButton(ID_UPLOAD_BANNER, R.drawable.hergram_ic_wallpaper,
                hasBanner ? "Сменить баннер профиля" : "Загрузить баннер профиля"));
        if (hasBanner) {
            items.add(UItem.asButton(ID_CLEAR_BANNER, R.drawable.hergram_ic_delete, "Удалить баннер"));
        }
        items.add(UItem.asShadow("Баннер сохраняется в Firebase и виден другим пользователям HerGram."));

        items.add(UItem.asHeader("Градиент имени"));
        for (int i = 0; i < GRADIENTS.length; i++) {
            items.add(UItem.asButton(ID_GRAD_BASE + i, R.drawable.hergram_ic_gradient, (String) GRADIENTS[i][0]));
        }
        items.add(UItem.asShadow("Данные синхронизируются напрямую через Firebase RTDB (без сторонних ботов)."));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_UPLOAD_BANNER) {
            Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
            pick.setType("image/*");
            startActivityForResult(Intent.createChooser(pick, "Выберите баннер"), REQ_PICK_BANNER);
        } else if (item.id == ID_CLEAR_BANNER) {
            HerProfileCloud.clearBanner(ok -> {
                if (ok) {
                    myRecord = null;
                    listView.adapter.update(true);
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Баннер удалён").show();
                } else {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Ошибка Firebase").show();
                }
            });
        } else if (item.id >= ID_GRAD_BASE && item.id < ID_GRAD_BASE + GRADIENTS.length) {
            int idx = item.id - ID_GRAD_BASE;
            int c1 = (Integer) GRADIENTS[idx][1];
            int c2 = (Integer) GRADIENTS[idx][2];
            HerProfileCloud.saveGradient(c1, c2, ok -> BulletinFactory.of(this)
                    .createSimpleBulletin(R.raw.info, ok ? "Градиент сохранён в облако" : "Не удалось сохранить в Firebase")
                    .show());
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQ_PICK_BANNER && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Загружаю баннер в Firebase...").show();
                HerProfileCloud.saveBanner(uri, ok -> {
                    BulletinFactory.of(this).createSimpleBulletin(R.raw.info, ok ? "Баннер сохранён!" : "Ошибка загрузки баннера").show();
                    if (ok) {
                        HerProfileCloud.fetchUser(UserConfig.getInstance(currentAccount).getClientUserId(), rec -> {
                            myRecord = rec;
                            listView.adapter.update(true);
                        });
                    }
                });
            }
        }
        super.onActivityResultFragment(requestCode, resultCode, data);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
