package com.example.utils

object LocalizationUtils {

    private val stringsMap = mapOf(
        // Navigation Tabs
        "tab_home" to mapOf("ar" to "الرئيسية", "en" to "Home", "fr" to "Accueil", "es" to "Inicio"),
        "tab_analytics" to mapOf("ar" to "التقارير", "en" to "Analytics", "fr" to "Rapports", "es" to "Analítica"),
        "tab_transactions" to mapOf("ar" to "المعاملات", "en" to "Transactions", "fr" to "Transactions", "es" to "Transacciones"),
        "tab_categories" to mapOf("ar" to "الميزانيات", "en" to "Budgets", "fr" to "Budgets", "es" to "Presupuestos"),
        "tab_goals" to mapOf("ar" to "الأهداف", "en" to "Goals", "fr" to "Objectifs", "es" to "Objetivos"),
        "tab_settings" to mapOf("ar" to "الإعدادات", "en" to "Settings", "fr" to "Paramètres", "es" to "Ajustes"),

        // Developer Credit & Tagline
        "developer_credit" to mapOf(
            "ar" to "صُنِع بـ ♥️ من حمزة السردي 🇯🇴",
            "en" to "Made with ♥️ by Hamzah Al-Sardi 🇯🇴",
            "fr" to "Fait avec ♥️ par Hamzah Al-Sardi 🇯🇴",
            "es" to "Hecho con ♥️ por Hamzah Al-Sardi 🇯🇴"
        ),
        "app_tagline" to mapOf(
            "ar" to "تطبيق وَفِّر - إدارة الراتب والميزانية الذكية",
            "en" to "Wafer App - Smart Salary & Budget Manager",
            "fr" to "Wafer App - Gestionnaire Intelligent de Salaire et Budget",
            "es" to "Wafer App - Gestor Inteligente de Salario y Presupuesto"
        ),

        // Dashboard Screen
        "dashboard_monthly_salary" to mapOf("ar" to "الراتب الشهري الصافي", "en" to "Net Monthly Salary", "fr" to "Salaire Mensuel Net", "es" to "Salario Mensual Neto"),
        "dashboard_salary_set" to mapOf("ar" to "الراتب الشهري المحدد", "en" to "Configured Monthly Salary", "fr" to "Salaire Mensuel Défini", "es" to "Salario Mensual Configurado"),
        "dashboard_remaining" to mapOf("ar" to "المتبقي الآن", "en" to "Remaining Balance", "fr" to "Solde Restant", "es" to "Saldo Restante"),
        "dashboard_remaining_salary" to mapOf("ar" to "المتبقي من الراتب", "en" to "Remaining Salary", "fr" to "Reste du Salaire", "es" to "Salario Restante"),
        "dashboard_total_spent" to mapOf("ar" to "المصروفات الحالية", "en" to "Current Expenses", "fr" to "Dépenses Actuelles", "es" to "Gastos Actuales"),
        "dashboard_spent_ratio" to mapOf("ar" to "نسبة المستهلك من الراتب", "en" to "Spent Salary Ratio", "fr" to "Ratio Dépense/Salaire", "es" to "Proporción del Salario Gastada"),
        "dashboard_total_income" to mapOf("ar" to "إجمالي الدخل", "en" to "Total Income", "fr" to "Revenu Total", "es" to "Ingresos Totales"),
        "dashboard_payday_countdown" to mapOf("ar" to "العد التنازلي للراتب القادم", "en" to "Payday Countdown", "fr" to "Compte à rebours du salaire", "es" to "Cuenta regresiva del salario"),
        "dashboard_days" to mapOf("ar" to "أيام متبقية", "en" to "days left", "fr" to "jours restants", "es" to "días restantes"),
        "dashboard_daily_limit" to mapOf("ar" to "المصروف اليومي الموصى به", "en" to "Recommended Daily Limit", "fr" to "Limite Quotidienne Recommandée", "es" to "Límite Diario Recomendado"),
        "dashboard_per_day" to mapOf("ar" to "يومياً", "en" to "per day", "fr" to "par jour", "es" to "por día"),
        "dashboard_quick_add_expense" to mapOf("ar" to "+ إضافة مصروف", "en" to "+ Add Expense", "fr" to "+ Ajouter Dépense", "es" to "+ Añadir Gasto"),
        "dashboard_quick_add_income" to mapOf("ar" to "+ إضافة دخل", "en" to "+ Add Income", "fr" to "+ Ajouter Revenu", "es" to "+ Añadir Ingreso"),
        "dashboard_add_expense_btn" to mapOf("ar" to "إضافة مصروف", "en" to "Add Expense", "fr" to "Ajouter Dépense", "es" to "Añadir Gasto"),
        "dashboard_budgets_btn" to mapOf("ar" to "الميزانيات", "en" to "Budgets", "fr" to "Budgets", "es" to "Presupuestos"),
        "dashboard_recent_transactions" to mapOf("ar" to "آخر المعاملات المالية", "en" to "Recent Transactions", "fr" to "Transactions Récentes", "es" to "Transacciones Recientes"),
        "dashboard_view_all" to mapOf("ar" to "عرض الكل", "en" to "View All", "fr" to "Voir Tout", "es" to "Ver Todo"),
        "dashboard_no_transactions" to mapOf("ar" to "لا توجد معاملات مسجلة حتى الآن", "en" to "No transactions recorded yet", "fr" to "Aucune transaction enregistrée", "es" to "No hay transacciones registradas aún"),
        "dashboard_edit_salary_title" to mapOf("ar" to "تحديث بيانات الراتب الشهري", "en" to "Update Monthly Salary", "fr" to "Mettre à jour le salaire", "es" to "Actualizar salario mensual"),
        "dashboard_payday_day" to mapOf("ar" to "يوم استلام الراتب (1-31)", "en" to "Payday Date (1-31)", "fr" to "Jour de paie (1-31)", "es" to "Día de pago (1-31)"),
        "dashboard_save" to mapOf("ar" to "حفظ البيانات", "en" to "Save", "fr" to "Enregistrer", "es" to "Guardar"),
        "dashboard_cancel" to mapOf("ar" to "إلغاء", "en" to "Cancel", "fr" to "Annuler", "es" to "Cancelar"),
        "dashboard_add_tx_title" to mapOf("ar" to "تسجيل معاملة مالية جديدة", "en" to "Record New Transaction", "fr" to "Nouvelle transaction", "es" to "Nueva transacción"),
        "dashboard_tx_name" to mapOf("ar" to "عنوان المعاملة", "en" to "Transaction Title", "fr" to "Titre de la transaction", "es" to "Título de la transacción"),
        "dashboard_tx_amount" to mapOf("ar" to "المبلغ", "en" to "Amount", "fr" to "Montant", "es" to "Monto"),
        "dashboard_tx_type" to mapOf("ar" to "نوع المعاملة", "en" to "Transaction Type", "fr" to "Type de transaction", "es" to "Tipo de transacción"),
        "dashboard_tx_expense" to mapOf("ar" to "مصروف (-)", "en" to "Expense (-)", "fr" to "Dépense (-)", "es" to "Gasto (-)"),
        "dashboard_tx_income" to mapOf("ar" to "دخل (+)", "en" to "Income (+)", "fr" to "Revenu (+)", "es" to "Ingreso (+)"),
        "dashboard_tx_payment_method" to mapOf("ar" to "طريقة الدفع", "en" to "Payment Method", "fr" to "Moyen de paiement", "es" to "Método de pago"),
        "dashboard_tx_cash" to mapOf("ar" to "نقداً (كاش)", "en" to "Cash", "fr" to "Espèces", "es" to "Efectivo"),
        "dashboard_tx_card" to mapOf("ar" to "بطاقة بنكية", "en" to "Bank Card", "fr" to "Carte bancaire", "es" to "Tarjeta bancaria"),
        "dashboard_tx_gpay" to mapOf("ar" to "Google Pay", "en" to "Google Pay", "fr" to "Google Pay", "es" to "Google Pay"),
        "dashboard_tx_transfer" to mapOf("ar" to "تحويل بنكي", "en" to "Bank Transfer", "fr" to "Virement bancaire", "es" to "Transferencia bancaria"),

        // Analytics Screen
        "analytics_title" to mapOf("ar" to "التقارير المالية والتحليلات", "en" to "Financial Reports & Analytics", "fr" to "Rapports Financiers & Analyses", "es" to "Informes Financieros y Analítica"),
        "analytics_expense_by_category" to mapOf("ar" to "توزيع المصروفات حسب الفئة", "en" to "Expenses by Category", "fr" to "Dépenses par Catégorie", "es" to "Gastos por Categoría"),
        "analytics_cashflow" to mapOf("ar" to "مقارنة الدخل مع المصروفات", "en" to "Income vs Expense Breakdown", "fr" to "Revenu vs Dépenses", "es" to "Ingresos vs Gastos"),
        "analytics_savings_rate" to mapOf("ar" to "نسبة الادخار الحالية", "en" to "Savings Rate", "fr" to "Taux d'Épargne", "es" to "Tasa de Ahorro"),
        "analytics_smart_tips" to mapOf("ar" to "تحليلات واقتراحات وَفِّر الذكية", "en" to "Wafer Smart Insights", "fr" to "Conseils Intelligents Wafer", "es" to "Análisis Inteligentes Wafer"),

        // Transactions Screen
        "transactions_title" to mapOf("ar" to "سجل جميع المعاملات المالية", "en" to "All Financial Transactions", "fr" to "Historique des Transactions", "es" to "Historial de Transacciones"),
        "transactions_search_placeholder" to mapOf("ar" to "بحث عن معاملة أو ملاحظة...", "en" to "Search transactions...", "fr" to "Rechercher une transaction...", "es" to "Buscar transacciones..."),
        "transactions_all_categories" to mapOf("ar" to "جميع الفئات", "en" to "All Categories", "fr" to "Toutes les catégories", "es" to "Todas las categorías"),
        "transactions_all_methods" to mapOf("ar" to "جميع وسائل الدفع", "en" to "All Payment Methods", "fr" to "Tous les moyens de paiement", "es" to "Todos los métodos de pago"),
        "transactions_no_match" to mapOf("ar" to "لا توجد معاملات تطابق شروط البحث", "en" to "No matching transactions found", "fr" to "Aucune transaction correspondante", "es" to "No se encontraron transacciones coincidentes"),
        "undo_delete" to mapOf("ar" to "تراجع (استرجاع)", "en" to "Undo", "fr" to "Annuler", "es" to "Deshacer"),
        "transaction_deleted_msg" to mapOf("ar" to "تم حذف المعاملة بنجاح", "en" to "Transaction deleted", "fr" to "Transaction supprimée", "es" to "Transacción eliminada"),
        "transaction_restored_msg" to mapOf("ar" to "تم استرجاع المعاملة المحذوفة بنجاح", "en" to "Transaction restored successfully", "fr" to "Transaction restaurée avec succès", "es" to "Transacción restaurada con éxito"),

        // Categories & Budgets Screen
        "categories_title" to mapOf("ar" to "تخصيص الفئات والميزانيات", "en" to "Categories & Budget Limits", "fr" to "Catégories et Limites", "es" to "Categorías y Límites"),
        "categories_total_allocated" to mapOf("ar" to "إجمالي سقف الميزانيات المخصصة", "en" to "Total Allocated Budget Limits", "fr" to "Plafond Total des Budgets Alloués", "es" to "Límite Total de Presupuestos Asignados"),
        "categories_add_new" to mapOf("ar" to "+ إضافة فئة جديدة", "en" to "+ Add New Category", "fr" to "+ Nouvelle Catégorie", "es" to "+ Nueva Categoría"),
        "categories_name_ar" to mapOf("ar" to "اسم الفئة بالعربية", "en" to "Category Name (Arabic)", "fr" to "Nom de catégorie (Arabe)", "es" to "Nombre de categoría (Árabe)"),
        "categories_name_en" to mapOf("ar" to "اسم الفئة بالإنجليزية", "en" to "Category Name (English)", "fr" to "Nom de catégorie (Anglais)", "es" to "Nombre de categoría (Inglés)"),
        "categories_budget_limit" to mapOf("ar" to "سقف الميزانية الشهري", "en" to "Monthly Budget Limit", "fr" to "Plafond Budgétaire Mensuel", "es" to "Límite Presupuestario Mensual"),
        "categories_spent" to mapOf("ar" to "المصروف", "en" to "Spent", "fr" to "Dépensé", "es" to "Gastado"),
        "categories_limit" to mapOf("ar" to "السقف", "en" to "Limit", "fr" to "Plafond", "es" to "Límite"),

        // Savings Goals Screen
        "goals_title" to mapOf("ar" to "الأهداف المالية وحصالة الادخار", "en" to "Financial Savings Goals", "fr" to "Objectifs d'Épargne Financière", "es" to "Objetivos de Ahorro Financiero"),
        "goals_add_new" to mapOf("ar" to "+ إضافة هدف جديد", "en" to "+ Add New Goal", "fr" to "+ Nouvel Objectif", "es" to "+ Nueva Meta"),
        "goals_target" to mapOf("ar" to "المبلغ المستهدف", "en" to "Target Amount", "fr" to "Montant Cible", "es" to "Monto Objetivo"),
        "goals_current" to mapOf("ar" to "المبلغ المدخر حالياً", "en" to "Currently Saved", "fr" to "Montant Actuel Épargné", "es" to "Monto Actual Ahorrado"),
        "goals_deposit" to mapOf("ar" to "إيداع في الحصالة", "en" to "Deposit Funds", "fr" to "Déposer des Fonds", "es" to "Depositar Fondos"),
        "goals_days_remaining" to mapOf("ar" to "أيام متبقية للوصول للهدف", "en" to "Days Left", "fr" to "Jours Restants", "es" to "Días Restantes"),

        // Settings Screen
        "settings_title" to mapOf("ar" to "الإعدادات والتخصيص", "en" to "Settings & Customization", "fr" to "Paramètres & Personnalisation", "es" to "Ajustes y Personalización"),
        "settings_theme_color" to mapOf("ar" to "تعديل ألوان التطبيق (Theme)", "en" to "App Theme Color Customization", "fr" to "Personnalisation de la Couleur du Thème", "es" to "Personalización de Color del Tema"),
        "settings_currency" to mapOf("ar" to "عملة التطبيق الرئيسية", "en" to "Default App Currency", "fr" to "Devise par Défaut", "es" to "Moneda Predeterminada"),
        "settings_account" to mapOf("ar" to "حساب Google والمزامنة السحابية", "en" to "Google Account & Cloud Sync", "fr" to "Compte Google & Synchro Nuage", "es" to "Cuenta de Google y Sincronización en la Nube"),
        "settings_btn_google_signin" to mapOf("ar" to "تسجيل الدخول بـ Google", "en" to "Sign in with Google", "fr" to "Se connecter avec Google", "es" to "Iniciar sesión con Google"),
        "settings_btn_google_signout" to mapOf("ar" to "تسجيل الخروج", "en" to "Sign Out", "fr" to "Se Déconnecter", "es" to "Cerrar Sesión"),
        "settings_security_biometric" to mapOf("ar" to "الحماية ببصمة الأصبع (Biometric)", "en" to "Biometric Fingerprint Lock", "fr" to "Verrouillage Biométrique", "es" to "Bloqueo Biométrico"),
        "settings_language" to mapOf("ar" to "لغة التطبيق (Multilingual)", "en" to "App Language", "fr" to "Langue de l'application", "es" to "Idioma de la aplicación"),
        "settings_export_reports" to mapOf("ar" to "تصدير التقارير المالية (PDF & Excel)", "en" to "Export Financial Reports (PDF & Excel)", "fr" to "Exporter Rapports Financiers (PDF & Excel)", "es" to "Exportar Informes Financieros (PDF y Excel)"),
        "settings_backup_restore" to mapOf("ar" to "النسخ الاحتياطي المشفر والاستعادة", "en" to "Encrypted Backup & Restore", "fr" to "Sauvegarde Chiffrée & Restauration", "es" to "Copia de Seguridad Cifrada y Restauración"),
        "settings_export_backup" to mapOf("ar" to "تصدير النسخة", "en" to "Export Backup", "fr" to "Exporter Sauvegarde", "es" to "Exportar Copia"),
        "settings_import_backup" to mapOf("ar" to "استعادة النسخة", "en" to "Import Backup", "fr" to "Importer Sauvegarde", "es" to "Restaurar Copia"),
        "settings_sync_gpay" to mapOf("ar" to "ربط Google Pay للمزامنة", "en" to "Connect Google Pay for Sync", "fr" to "Connecter Google Pay pour la Synchro", "es" to "Conectar Google Pay para Sincronización")
    )

    fun getString(key: String, lang: String): String {
        val keyMap = stringsMap[key] ?: return key
        return keyMap[lang] ?: keyMap["ar"] ?: keyMap["en"] ?: key
    }
}
