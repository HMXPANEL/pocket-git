package com.aor.pocketgit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AbsListView;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.widget.Toolbar;
import com.aor.pocketgit.R;
import com.aor.pocketgit.adapters.CommitAdapter;
import com.aor.pocketgit.data.Project;
import com.aor.pocketgit.database.ProjectsDataSource;
import java.io.File;
import java.io.IOException;
import org.eclipse.jgit.lib.Constants;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.lib.RepositoryBuilder;
import org.eclipse.jgit.revplot.PlotCommit;
import org.eclipse.jgit.revplot.PlotCommitList;
import org.eclipse.jgit.revplot.PlotLane;
import org.eclipse.jgit.revplot.PlotWalk;

public class LogActivity extends UpdatableActivity {
    public static final int COMMIT_SELECTED = 1;
    private static final int PAGE_SIZE = 100;
    private Project mProject;
    private PlotCommitList<PlotLane> mCommitList;
    private CommitAdapter mAdapter;
    private boolean mExhausted;
    private boolean mLoadingMore;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log);
        setSupportActionBar((Toolbar) findViewById(R.id.action_bar));
        String id = getIntent().getStringExtra("id");
        ProjectsDataSource datasource = new ProjectsDataSource(this);
        datasource.open();
        this.mProject = datasource.getProject(id);
        datasource.close();
        final ListView listLog = (ListView) findViewById(R.id.list_log);
        listLog.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
                Intent intent = new Intent(LogActivity.this, CommitActivity.class);
                intent.putExtra("id", Integer.toString(LogActivity.this.mProject.getId()));
                intent.putExtra(Constants.TYPE_COMMIT, ((PlotCommit) listLog.getAdapter().getItem(position)).getName());
                LogActivity.this.startActivityForResult(intent, 0);
            }
        });
        listLog.setOnScrollListener(new AbsListView.OnScrollListener() {
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            public void onScroll(AbsListView view, int firstVisibleItem, int visibleItemCount, int totalItemCount) {
                if (!LogActivity.this.mExhausted && !LogActivity.this.mLoadingMore && totalItemCount > 0 && firstVisibleItem + visibleItemCount >= totalItemCount) {
                    LogActivity.this.loadMoreCommits();
                }
            }
        });
        findViewById(R.id.progress).setVisibility(View.VISIBLE);
        new Thread(new Runnable() {
            public void run() {
                final PlotCommitList<PlotLane> result = LogActivity.this.initializeList();
                LogActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        LogActivity.this.findViewById(R.id.progress).setVisibility(View.GONE);
                        if (result == null) {
                            LogActivity.this.finish();
                        } else {
                            LogActivity.this.mCommitList = result;
                            LogActivity.this.mExhausted = result.size() < LogActivity.PAGE_SIZE;
                            LogActivity.this.mAdapter = new CommitAdapter(LogActivity.this, result);
                            ((ListView) LogActivity.this.findViewById(R.id.list_log)).setAdapter(LogActivity.this.mAdapter);
                        }
                    }
                });
            }
        }).start();
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private PlotCommitList<PlotLane> initializeList() {
        try {
            Repository repository = new RepositoryBuilder().setGitDir(new File(this.mProject.getLocalPath() + "/.git")).readEnvironment().build();
            PlotWalk revWalk = new PlotWalk(repository);
            revWalk.markStart(revWalk.parseCommit(repository.resolve(repository.getFullBranch())));
            PlotCommitList<PlotLane> plotCommitList = new PlotCommitList<>();
            plotCommitList.source(revWalk);
            plotCommitList.fillTo(PAGE_SIZE);
            return plotCommitList;
        } catch (IOException e) {
            Log.e("Pocket Git", "", e);
            Toast.makeText(this, "Failed to generate log", Toast.LENGTH_SHORT).show();
            return null;
        }
    }

    private void loadMoreCommits() {
        if (this.mCommitList == null || this.mAdapter == null) {
            return;
        }
        this.mLoadingMore = true;
        final int before = this.mCommitList.size();
        new Thread(new Runnable() {
            public void run() {
                try {
                    LogActivity.this.mCommitList.fillTo(before + PAGE_SIZE);
                } catch (Exception e) {
                    Log.e("Pocket Git", "", e);
                }
                LogActivity.this.runOnUiThread(new Runnable() {
                    public void run() {
                        LogActivity.this.mLoadingMore = false;
                        if (LogActivity.this.mCommitList.size() <= before) {
                            LogActivity.this.mExhausted = true;
                        } else {
                            LogActivity.this.mAdapter.refreshWidth();
                            LogActivity.this.mAdapter.notifyDataSetChanged();
                        }
                    }
                });
            }
        }).start();
    }

    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == 1) {
            String commit = data.getStringExtra(Constants.TYPE_COMMIT);
            Intent intent = new Intent();
            intent.putExtra(Constants.TYPE_COMMIT, commit);
            setResult(1, intent);
            finish();
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
