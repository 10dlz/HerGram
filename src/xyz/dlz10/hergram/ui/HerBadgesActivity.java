/*
 * Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
 * SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly
 */
package xyz.dlz10.hergram.ui;

import android.view.View;

import org.telegram.messenger.R;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.List;

import xyz.dlz10.hergram.HerBrand;
import xyz.dlz10.hergram.HerCloudBadges;

/**
 * Displays cloud badges synced automatically from Firebase RTDB (/hergram/badges.json).
 */
public class HerBadgesActivity extends UniversalFragment {

    private static final int ID_SYNC = 1;
    private static final int ID_BADGE_BASE = 100;

    @Override
    protected CharSequence getTitle() {
        return "Облачные значки";
    }

    @Override
    public boolean onFragmentCreate() {
        HerCloudBadges.syncNow(() -> {
            if (listView != null && listView.adapter != null) {
                listView.adapter.update(true);
            }
        });
        return super.onFragmentCreate();
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asButton(ID_SYNC, R.drawable.hergram_ic_restart_alt, "Обновить значки из Firebase"));
        List<HerCloudBadges.Badge> badges = HerCloudBadges.all();
        items.add(UItem.asHeader("Выданные значки (" + badges.size() + ")"));
        if (badges.isEmpty()) {
            items.add(UItem.asShadow("Список значков в облаке пока пуст. Значки выдаются разработчиком "
                    + HerBrand.AUTHOR_HANDLE + " и синхронизируются у всех автоматически."));
        } else {
            for (int i = 0; i < badges.size(); i++) {
                HerCloudBadges.Badge b = badges.get(i);
                items.add(UItem.asButton(ID_BADGE_BASE + i,
                        HerCloudBadges.createDrawable(b, org.telegram.messenger.AndroidUtilities.dp(24)),
                        b.displayTitle() + " (ID: " + b.peerId + ")"));
            }
            items.add(UItem.asShadow("Нажмите на любой значок для просмотра описания. Выдача: " + HerBrand.CHANNEL_HANDLE));
        }
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == ID_SYNC) {
            HerCloudBadges.syncNow(() -> {
                listView.adapter.update(true);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.info, "Значки синхронизированы").show();
            });
            return;
        }
        int idx = item.id - ID_BADGE_BASE;
        List<HerCloudBadges.Badge> badges = HerCloudBadges.all();
        if (idx >= 0 && idx < badges.size()) {
            HerCloudBadges.showBadgeSheet(getContext(), badges.get(idx));
        }
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
