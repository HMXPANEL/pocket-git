package com.aor.pocketgit.ui;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.ScrollView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.util.List;

/**
 * Minimal internal replacement for the abandoned
 * com.afollestad.material-dialogs MaterialDialog API surface used by
 * Pocket Git, backed by MaterialAlertDialogBuilder/AlertDialog.
 * Supports the Builder chain and callbacks the app actually uses:
 * title/content/iconRes, positive/negative/neutral buttons with
 * SingleButtonCallback, custom views and item lists with ListCallback.
 */
public class MaterialDialog {

    private AlertDialog mDialog;
    private View mCustomView;

    private MaterialDialog() {
    }

    public Button getActionButton(DialogAction action) {
        if (this.mDialog == null || action == null) {
            return null;
        }
        switch (action) {
            case POSITIVE:
                return this.mDialog.getButton(DialogInterface.BUTTON_POSITIVE);
            case NEGATIVE:
                return this.mDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            case NEUTRAL:
                return this.mDialog.getButton(DialogInterface.BUTTON_NEUTRAL);
            default:
                return null;
        }
    }

    public View getCustomView() {
        return this.mCustomView;
    }

    public View findViewById(int id) {
        if (this.mCustomView != null) {
            return this.mCustomView.findViewById(id);
        }
        return this.mDialog != null ? this.mDialog.findViewById(id) : null;
    }

    public void dismiss() {
        if (this.mDialog != null) {
            this.mDialog.dismiss();
        }
    }

    public void show() {
        if (this.mDialog != null) {
            this.mDialog.show();
        }
    }

    public boolean isShowing() {
        return this.mDialog != null && this.mDialog.isShowing();
    }

    public Window getWindow() {
        return this.mDialog != null ? this.mDialog.getWindow() : null;
    }

    public interface SingleButtonCallback {
        void onClick(MaterialDialog dialog, DialogAction which);
    }

    public interface ListCallback {
        void onSelection(MaterialDialog dialog, View view, int which, CharSequence text);
    }

    public static class Builder {
        private final Context mContext;
        private final MaterialAlertDialogBuilder mBuilder;
        private CharSequence mPositiveText;
        private CharSequence mNegativeText;
        private CharSequence mNeutralText;
        private SingleButtonCallback mOnPositive;
        private SingleButtonCallback mOnNegative;
        private SingleButtonCallback mOnNeutral;
        private View mCustomView;
        private boolean mWrapCustomView;
        private CharSequence[] mItems;
        private ListCallback mListCallback;

        public Builder(Context context) {
            this.mContext = context;
            this.mBuilder = new MaterialAlertDialogBuilder(context);
        }

        public Builder title(CharSequence title) {
            this.mBuilder.setTitle(title);
            return this;
        }

        public Builder title(int titleRes) {
            this.mBuilder.setTitle(titleRes);
            return this;
        }

        public Builder content(CharSequence content) {
            this.mBuilder.setMessage(content);
            return this;
        }

        public Builder content(int contentRes) {
            this.mBuilder.setMessage(contentRes);
            return this;
        }

        public Builder iconRes(int iconRes) {
            this.mBuilder.setIcon(iconRes);
            return this;
        }

        public Builder positiveText(CharSequence text) {
            this.mPositiveText = text;
            return this;
        }

        public Builder positiveText(int textRes) {
            this.mPositiveText = this.mContext.getString(textRes);
            return this;
        }

        public Builder negativeText(CharSequence text) {
            this.mNegativeText = text;
            return this;
        }

        public Builder negativeText(int textRes) {
            this.mNegativeText = this.mContext.getString(textRes);
            return this;
        }

        public Builder neutralText(CharSequence text) {
            this.mNeutralText = text;
            return this;
        }

        public Builder neutralText(int textRes) {
            this.mNeutralText = this.mContext.getString(textRes);
            return this;
        }

        public Builder onPositive(SingleButtonCallback callback) {
            this.mOnPositive = callback;
            return this;
        }

        public Builder onNegative(SingleButtonCallback callback) {
            this.mOnNegative = callback;
            return this;
        }

        public Builder onNeutral(SingleButtonCallback callback) {
            this.mOnNeutral = callback;
            return this;
        }

        public Builder customView(View view, boolean wrapInScrollView) {
            this.mCustomView = view;
            this.mWrapCustomView = wrapInScrollView;
            return this;
        }

        public Builder customView(int layoutRes, boolean wrapInScrollView) {
            View view = LayoutInflater.from(this.mContext).inflate(layoutRes, null);
            return customView(view, wrapInScrollView);
        }

        public Builder items(CharSequence... items) {
            this.mItems = items;
            return this;
        }

        public Builder items(List<? extends CharSequence> items) {
            this.mItems = items.toArray(new CharSequence[0]);
            return this;
        }

        public Builder itemsCallback(ListCallback callback) {
            this.mListCallback = callback;
            return this;
        }

        public Builder cancelable(boolean cancelable) {
            this.mBuilder.setCancelable(cancelable);
            return this;
        }

        public MaterialDialog build() {
            final MaterialDialog dialog = new MaterialDialog();
            if (this.mPositiveText != null || this.mOnPositive != null) {
                this.mBuilder.setPositiveButton(this.mPositiveText != null ? this.mPositiveText : this.mContext.getString(android.R.string.ok),
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int which) {
                                if (Builder.this.mOnPositive != null) {
                                    Builder.this.mOnPositive.onClick(dialog, DialogAction.POSITIVE);
                                }
                            }
                        });
            }
            if (this.mNegativeText != null || this.mOnNegative != null) {
                this.mBuilder.setNegativeButton(this.mNegativeText != null ? this.mNegativeText : this.mContext.getString(android.R.string.cancel),
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int which) {
                                if (Builder.this.mOnNegative != null) {
                                    Builder.this.mOnNegative.onClick(dialog, DialogAction.NEGATIVE);
                                }
                            }
                        });
            }
            if (this.mNeutralText != null || this.mOnNeutral != null) {
                this.mBuilder.setNeutralButton(this.mNeutralText != null ? this.mNeutralText : this.mContext.getString(android.R.string.ok),
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int which) {
                                if (Builder.this.mOnNeutral != null) {
                                    Builder.this.mOnNeutral.onClick(dialog, DialogAction.NEUTRAL);
                                }
                            }
                        });
            }
            if (this.mCustomView != null) {
                this.mBuilder.setView(this.mWrapCustomView ? wrapInScroll(this.mCustomView) : this.mCustomView);
                dialog.mCustomView = this.mCustomView;
            }
            if (this.mItems != null) {
                this.mBuilder.setItems(this.mItems, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int which) {
                        if (Builder.this.mListCallback != null) {
                            Builder.this.mListCallback.onSelection(dialog, null, which, Builder.this.mItems[which]);
                        }
                    }
                });
            }
            dialog.mDialog = this.mBuilder.create();
            return dialog;
        }

        public MaterialDialog show() {
            MaterialDialog dialog = build();
            dialog.show();
            return dialog;
        }

        private View wrapInScroll(View view) {
            ScrollView scrollView = new ScrollView(this.mContext);
            scrollView.addView(view);
            return scrollView;
        }
    }
}
