package com.aor.pocketgit.tasks;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.CheckoutConflictException;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.Repository;

/**
 * Runs a local checkout on a background thread and reports the result
 * on the main thread. Replaces the deprecated AsyncTask; the public
 * API (setListener(...).execute(repository, name)) is unchanged.
 */
public class CheckoutLocalTask {
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private String mDisplayName;
    private CheckoutTaskListener mListener;

    public interface CheckoutTaskListener {
        void checkedOut(String str);

        void conflict(String str);

        void error(String str);
    }

    public void execute(final Object... params) {
        new Thread(new Runnable() {
            public void run() {
                final Exception result = doInBackground(params);
                MAIN_HANDLER.post(new Runnable() {
                    public void run() {
                        onPostExecute(result);
                    }
                });
            }
        }).start();
    }

    private Exception doInBackground(Object... params) {
        Repository repository = (Repository) params[0];
        String name = (String) params[1];
        this.mDisplayName = name.substring(0, 8);
        if (name.startsWith(Constants.R_HEADS)) {
            this.mDisplayName = name.substring(11);
        }
        if (name.startsWith(Constants.R_TAGS)) {
            this.mDisplayName = name.substring(10);
        }
        try {
            new Git(repository).checkout().setName(name).call();
            repository.close();
            return null;
        } catch (Exception e) {
            Log.e("Pocket Git", "", e);
            repository.close();
            return e;
        } catch (Throwable th) {
            repository.close();
            throw th;
        }
    }

    private void onPostExecute(Exception e) {
        if (this.mListener == null) {
            return;
        }
        if (e == null) {
            this.mListener.checkedOut(this.mDisplayName);
        } else if (e instanceof CheckoutConflictException) {
            this.mListener.conflict(this.mDisplayName);
        } else {
            this.mListener.error(this.mDisplayName);
        }
    }

    public CheckoutLocalTask setListener(CheckoutTaskListener listener) {
        this.mListener = listener;
        return this;
    }
}
