package lt.fitplan.mobile;

import android.widget.LinearLayout;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Bendras visų ekranų pagrindas: trumpi priėjimai prie MainActivity paslaugų. */
abstract class Screen {
    protected final MainActivity host;
    protected final Ui ui;

    Screen(MainActivity host) {
        this.host = host;
        this.ui = host.ui();
    }

    protected Session session() {
        return host.session();
    }

    protected LinearLayout open(Page page, String title, String subtitle) {
        return host.open(page, title, subtitle);
    }

    protected <T> void run(Callable<T> action, Consumer<T> onSuccess) {
        host.run(action, onSuccess);
    }
}
