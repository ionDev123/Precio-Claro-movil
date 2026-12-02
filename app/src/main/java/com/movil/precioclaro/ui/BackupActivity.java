package com.movil.precioclaro.ui;

import com.movil.precioclaro.auth.SessionStore;

public class BackupActivity extends SimpleListActivity {
    @Override protected String getTitleText() { return "Respaldo"; }
    @Override protected void loadContent() {
        if (!"owner".equals(new SessionStore(this).role())) {
            addItem("Acceso restringido", "Sólo el propietario puede reemplazar respaldos completos.");
        } else {
            addItem("Snapshot remoto", "Exportar e importar mediante /api/data únicamente como respaldo/restauración.");
        }
    }
}
