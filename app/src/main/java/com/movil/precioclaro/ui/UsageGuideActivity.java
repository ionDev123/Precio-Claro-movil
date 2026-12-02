package com.movil.precioclaro.ui;

public class UsageGuideActivity extends SimpleListActivity {
    @Override
    protected String getTitleText() { return "Guía de Uso"; }

    @Override
    protected void loadContent() {
        addItem("📦 Registro de Productos",
                "Agrega productos desde la pantalla de inventario. Define costo, precio de venta y margen estimado.",
                "Guía", "purple");

        addItem("🛒 Control de Costos y Compras",
                "Registra compras por lote para actualizar automáticamente los costos promedio y el stock del inventario.",
                "Guía", "green");

        addItem("🔍 Consulta e Inventario",
                "Filtra rápidamente por productos activos o stock bajo para realizar reposiciones oportunas.",
                "Guía", "purple");

        addItem("💾 Respaldo y Sincronización",
                "Usa el botón de sincronización para mantener la app móvil sincronizada con el servidor principal.",
                "Guía", "green");
    }
}
