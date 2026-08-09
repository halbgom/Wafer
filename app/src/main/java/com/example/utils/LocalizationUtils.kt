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
        "dashboard_scan_sms" to mapOf("ar" to "قراءة SMS", "en" to "Scan SMS", "fr" to "Scanner SMS", "es" to "Escanear SMS"),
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

        "dashboard_archive_title" to mapOf(
            "ar" to "سجل وأرشيف الأشهر السابقة:",
            "en" to "Past Months History & Archive:",
            "fr" to "Historique et Archives des Mois Passés :",
            "es" to "Historial y Archivo de Meses Anteriores:"
        ),
        "dashboard_payday_selection_title" to mapOf(
            "ar" to "اختيار يوم نزول الراتب بحرية (من 1 إلى 31):",
            "en" to "Select Payday Date freely (1 to 31):",
            "fr" to "Choisir le jour de paie (1 à 31) :",
            "es" to "Seleccionar día de pago (1 a 31):"
        ),
        "dashboard_payday_day_label" to mapOf(
            "ar" to "يوم %d في الشهر",
            "en" to "Day %d of month",
            "fr" to "Jour %d du mois",
            "es" to "Día %d del mes"
        ),

        // Analytics Screen
        "analytics_title" to mapOf("ar" to "التقارير المالية والتحليلات", "en" to "Financial Reports & Analytics", "fr" to "Rapports Financiers & Analyses", "es" to "Informes Financieros y Analítica"),
        "analytics_banner_analytics" to mapOf(
            "ar" to "نظرة شاملة وتحليل دقيق لتوزيع مصروفاتك وتدفقاتك المالية خلال الشهر.",
            "en" to "Comprehensive overview and detailed breakdown of your monthly expenses.",
            "fr" to "Aperçu complet et analyse détaillée de vos dépenses mensuelles.",
            "es" to "Visión general completa y desglose detallado de sus gastos mensuales."
        ),
        "analytics_banner_budgets" to mapOf(
            "ar" to "متابعة حدود الميزانية المخصصة لكل فئة وتنبيهات الاستهلاك.",
            "en" to "Track budget limits and spending progress per category.",
            "fr" to "Suivi des limites budgétaires et alertes de consommation par catégorie.",
            "es" to "Seguimiento de límites presupuestarios y alertas por categoría."
        ),
        "analytics_banner_goals" to mapOf(
            "ar" to "إدارة أهداف التوفير والادخار ومتابعة نسبة الإنجاز لكل هدف.",
            "en" to "Manage savings goals and track completion progress.",
            "fr" to "Gérer les objectifs d'épargne et suivre la progression.",
            "es" to "Gestionar objetivos de ahorro y seguimiento del progreso."
        ),
        "analytics_banner_transactions" to mapOf(
            "ar" to "سجل واستعراض كافة العمليات المالية مع إمكانية التصفية والبحث.",
            "en" to "View and filter all your recorded transactions.",
            "fr" to "Afficher et filtrer toutes vos transactions enregistrées.",
            "es" to "Ver y filtrar todas sus transacciones registradas."
        ),
        "analytics_banner_debts" to mapOf(
            "ar" to "متابعة الديون والالتزامات والأقساط الشهرية المخصومة من الراتب.",
            "en" to "Track debts, liabilities, and monthly installments deducted from salary.",
            "fr" to "Suivez les dettes, engagements et versements mensuels déduits du salaire.",
            "es" to "Rastree deudas, obligaciones y cuotas mensuales deducidas del salario."
        ),
        "debts_title" to mapOf(
            "ar" to "الديون والالتزامات",
            "en" to "Debts & Liabilities",
            "fr" to "Dettes et Engagements",
            "es" to "Deudas y Obligaciones"
        ),
        "debts_monthly_installment" to mapOf(
            "ar" to "القسط الشهري",
            "en" to "Monthly Installment",
            "fr" to "Versement Mensuel",
            "es" to "Cuota Mensual"
        ),
        "debts_remaining_amount" to mapOf(
            "ar" to "المبلغ المتبقي",
            "en" to "Remaining Amount",
            "fr" to "Montant Restant",
            "es" to "Monto Restante"
        ),
        "debts_pay_installment" to mapOf(
            "ar" to "سداد دفعة",
            "en" to "Make Payment",
            "fr" to "Effectuer un Paiement",
            "es" to "Realizar Pago"
        ),
        "debts_add_new" to mapOf(
            "ar" to "إضافة دين/قسط جديد",
            "en" to "Add New Debt",
            "fr" to "Ajouter une Dette",
            "es" to "Agregar Nueva Deuda"
        ),
        "debts_total_amount" to mapOf(
            "ar" to "إجمالي الدين الأصلي",
            "en" to "Total Debt Amount",
            "fr" to "Montant Total de la Dette",
            "es" to "Monto Total de la Deuda"
        ),
        "debts_due_day" to mapOf(
            "ar" to "يوم الاستحقاق الشهري",
            "en" to "Monthly Due Day",
            "fr" to "Jour d'échéance mensuel",
            "es" to "Día de vencimiento mensual"
        ),
        "debts_paid" to mapOf(
            "ar" to "المبلغ المسدد",
            "en" to "Paid Amount",
            "fr" to "Montant Payé",
            "es" to "Monto Pagado"
        ),
        "debts_no_debts" to mapOf(
            "ar" to "لا توجد ديون أو التزامات قائمة حالياً",
            "en" to "No active debts or liabilities currently",
            "fr" to "Aucune dette ou engagement actif actuellement",
            "es" to "No hay deudas u obligaciones activas actualmente"
        ),
        "debts_impact_notice" to mapOf(
            "ar" to "يتم خصم مجموع الأقساط الشهرية تلقائياً من 'الراتب الصافي المتاح' في الشاشة الرئيسية.",
            "en" to "Total monthly installments are automatically deducted from 'Net Available Salary' on the dashboard.",
            "fr" to "Le total des versements mensuels est automatiquement déduit du 'Salaire Net Disponible' sur le tableau de bord.",
            "es" to "El total de cuotas mensuales se deduce automáticamente del 'Sueldo Neto Disponible' en el panel."
        ),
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

        "transactions_sms_confirmed" to mapOf("ar" to "SMS مؤكد", "en" to "Bank SMS Confirmed", "fr" to "SMS Banque Confirmé", "es" to "SMS Banco Confirmado"),
        "transactions_sms_unconfirmed" to mapOf("ar" to "SMS غير مؤكد", "en" to "Bank SMS Unconfirmed", "fr" to "SMS Banque Non Confirmé", "es" to "SMS Banco Sin Confirmar"),
        "transactions_sms_warning_banner" to mapOf(
            "ar" to "مستبعدة من التقارير والميزانية حتى تأكيدها",
            "en" to "Excluded from analytics & budget until confirmed",
            "fr" to "Exclus des rapports et budgets jusqu'à confirmation",
            "es" to "Excluido de informes y presupuestos hasta ser confirmado"
        ),
        "transactions_confirm_btn" to mapOf("ar" to "تأكيد", "en" to "Confirm", "fr" to "Confirmer", "es" to "Confirmar"),

        "transactions_selected_cnt" to mapOf("ar" to "محدد: %d", "en" to "Selected: %d", "fr" to "Sélectionné : %d", "es" to "Seleccionado: %d"),
        "transactions_deselect_all" to mapOf("ar" to "إلغاء التحديد", "en" to "Cancel Selection", "fr" to "Annuler la Sélection", "es" to "Cancelar Selección"),
        "transactions_select_all" to mapOf("ar" to "تحديد الكل", "en" to "Select All", "fr" to "Tout Sélectionner", "es" to "Seleccionar Todo"),
        "transactions_share_selected" to mapOf("ar" to "مشاركة المعاملات المحددة", "en" to "Share Selected Transactions", "fr" to "Partager les Transactions Sélectionnées", "es" to "Compartir Transacciones Seleccionadas"),
        "transactions_delete_selected" to mapOf("ar" to "حذف المعاملات المحددة", "en" to "Delete Selected Transactions", "fr" to "Supprimer les Transactions Sélectionnées", "es" to "Eliminar Transacciones Seleccionadas"),

        // Categories & Budgets Screen
        "categories_title" to mapOf("ar" to "تخصيص الفئات والميزانيات", "en" to "Categories & Budget Limits", "fr" to "Catégories et Limites", "es" to "Categorías y Límites"),
        "categories_total_allocated" to mapOf("ar" to "إجمالي سقف الميزانيات المخصصة", "en" to "Total Allocated Budget Limits", "fr" to "Plafond Total des Budgets Alloués", "es" to "Límite Total de Presupuestos Asignados"),
        "categories_add_new" to mapOf("ar" to "+ إضافة فئة جديدة", "en" to "+ Add New Category", "fr" to "+ Nouvelle Catégorie", "es" to "+ Nueva Categoría"),
        "categories_name_ar" to mapOf("ar" to "اسم الفئة بالعربية", "en" to "Category Name (Arabic)", "fr" to "Nom de catégorie (Arabe)", "es" to "Nombre de categoría (Árabe)"),
        "categories_name_en" to mapOf("ar" to "اسم الفئة بالإنجليزية", "en" to "Category Name (English)", "fr" to "Nom de catégorie (Anglais)", "es" to "Nombre de categoría (Inglés)"),
        "categories_budget_limit" to mapOf("ar" to "سقف الميزانية الشهري", "en" to "Monthly Budget Limit", "fr" to "Plafond Budgétaire Mensuel", "es" to "Límite Presupuestario Mensual"),
        "categories_spent" to mapOf("ar" to "المصروف", "en" to "Spent", "fr" to "Dépensé", "es" to "Gastado"),
        "categories_limit" to mapOf("ar" to "السقف", "en" to "Limit", "fr" to "Plafond", "es" to "Límite"),
        "categories_unrestricted" to mapOf("ar" to "غير محدد (مفتوح)", "en" to "Unrestricted (Open)", "fr" to "Illimité (Ouvert)", "es" to "Sin límite (Abierto)"),
        "categories_free_budget" to mapOf("ar" to "ميزانية حرة", "en" to "Free Budget", "fr" to "Budget Libre", "es" to "Presupuesto Libre"),
        "categories_remove_limit" to mapOf("ar" to "إلغاء السقف (مفتوح)", "en" to "Remove Limit (Open)", "fr" to "Supprimer la limite (Ouvert)", "es" to "Quitar límite (Abierto)"),
        "categories_custom_badge" to mapOf("ar" to "مخصصة", "en" to "Custom", "fr" to "Personnalisée", "es" to "Personalizada"),
        "categories_customize_emojis" to mapOf("ar" to "تخصيص الفئات والرموز التعبيرية (Emojis)", "en" to "Customize Categories & Emojis", "fr" to "Personnaliser Catégories & Émojis", "es" to "Personalizar Categorías y Emojis"),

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
        "settings_sync_gpay" to mapOf("ar" to "ربط Google Pay للمزامنة", "en" to "Connect Google Pay for Sync", "fr" to "Connecter Google Pay pour la Synchro", "es" to "Conectar Google Pay para Sincronización"),

        // Empty State Guide
        "empty_guide_title" to mapOf("ar" to "لا توجد مصاريف أو معاملات بعد", "en" to "No expenses or transactions yet", "fr" to "Aucune dépense ou transaction pour l'instant", "es" to "Sin gastos ni transacciones aún"),
        "empty_guide_subtitle" to mapOf("ar" to "دليل البداية السريعة وإرشادات التحكم", "en" to "Quick start guide & control instructions", "fr" to "Guide de démarrage rapide et instructions", "es" to "Guía de inicio rápido e instrucciones"),
        "empty_guide_sms_title" to mapOf("ar" to "التقاط الرسائل البنكية تلقائياً (SMS)", "en" to "Automatic Bank SMS Capture", "fr" to "Capture Automatique des SMS Bancaires", "es" to "Captura Automática de SMS Bancarios"),
        "empty_guide_sms_desc" to mapOf("ar" to "يقرأ التطبيق إشعارات الشراء والإيداع فور وصولها من بنكك ويضيف المصروف تلقائياً.", "en" to "Reads purchase and deposit SMS notifications from your bank and logs expenses automatically.", "fr" to "Lit les notifications SMS d'achat et de dépôt de votre banque et ajoute automatiquement la dépense.", "es" to "Lee las notificaciones SMS de compra y depósito de su banco y agrega el gasto automáticamente."),
        "empty_guide_add_title" to mapOf("ar" to "إضافة المصاريف يدوياً", "en" to "Manual Expense Addition", "fr" to "Ajout Manuel de Dépense", "es" to "Adición Manual de Gastos"),
        "empty_guide_add_desc" to mapOf("ar" to "اضغط على زر الزائد (+) لإدخال مصاريف أو إيرادات جديدة مع تحديد الفئة وطريقة الدفع.", "en" to "Tap (+) to enter new expenses or income with category and payment method selection.", "fr" to "Appuyez sur (+) pour saisir de nouvelles dépenses ou revenus avec catégorie et mode de paiement.", "es" to "Toque (+) para ingresar nuevos gastos o ingresos con categoría y método de pago."),
        "empty_guide_swipe_title" to mapOf("ar" to "إيماءات السحب الذكية", "en" to "Smart Swipe Gestures", "fr" to "Gestes de Glissement Intelligents", "es" to "Gestos de Deslizamiento Inteligentes"),
        "empty_guide_swipe_desc" to mapOf("ar" to "اسحب المعاملة لليمين للحذف الفوري (مع إمكانية التراجع)، أو اسحب لليسار لتعديل تفاصيلها.", "en" to "Swipe right for instant delete (with undo option), or swipe left to edit details.", "fr" to "Glissez vers la droite pour supprimer (avec annulation), ou vers la gauche pour modifier.", "es" to "Deslice a la derecha para eliminar (con deshacer), o a la izquierda para editar."),
        "empty_guide_scan_sms_btn" to mapOf("ar" to "فحص SMS", "en" to "Scan SMS", "fr" to "Scanner SMS", "es" to "Escanear SMS"),

        // Dialogs & Shared Controls
        "dialog_edit_tx_title" to mapOf("ar" to "تعديل بيانات المعاملة", "en" to "Edit Transaction", "fr" to "Modifier la Transaction", "es" to "Editar Transacción"),
        "dialog_edit_tx_save" to mapOf("ar" to "حفظ التغييرات", "en" to "Save Changes", "fr" to "Enregistrer les modifications", "es" to "Guardar cambios"),
        "dialog_cancel" to mapOf("ar" to "إلغاء", "en" to "Cancel", "fr" to "Annuler", "es" to "Cancelar"),
        "dialog_add" to mapOf("ar" to "إضافة", "en" to "Add", "fr" to "Ajouter", "es" to "Añadir"),
        "tx_untitled" to mapOf("ar" to "معاملة بدون عنوان", "en" to "Untitled Transaction", "fr" to "Transaction Sans Titre", "es" to "Transacción Sin Título"),
        "notes_optional" to mapOf("ar" to "الملاحظات (اختياري)", "en" to "Notes (Optional)", "fr" to "Remarques (Optionnel)", "es" to "Notas (Opcional)"),

        // Payment Methods
        "payment_sms_bank" to mapOf("ar" to "رسالة بنكية (SMS)", "en" to "Bank SMS", "fr" to "SMS Banque", "es" to "SMS Banco"),
        "payment_cash" to mapOf("ar" to "نقداً (كاش)", "en" to "Cash", "fr" to "Espèces", "es" to "Efectivo"),
        "payment_credit_card" to mapOf("ar" to "بطاقة ائتمان", "en" to "Credit Card", "fr" to "Carte de Crédit", "es" to "Tarjeta de Crédito"),
        "payment_bank_transfer" to mapOf("ar" to "تحويل بنكي", "en" to "Bank Transfer", "fr" to "Virement Bancaire", "es" to "Transferencia Bancaria"),

        // Pro Version & Paywall Strings
        "pro_title" to mapOf("ar" to "النسخة الكاملة - Wafer Pro", "en" to "Wafer Pro Lifetime Access", "fr" to "Version Complète Wafer Pro", "es" to "Versión Completa Wafer Pro"),
        "pro_badge_active" to mapOf("ar" to "النسخة الكاملة مفعلة مدى الحياة 👑", "en" to "Pro Version Activated Lifetime 👑", "fr" to "Version Pro Activée à vie 👑", "es" to "Versión Pro Activada de por vida 👑"),
        "pro_upgrade_btn" to mapOf("ar" to "الترقية للنسخة الكاملة ($1.45 مدى الحياة) 🔒", "en" to "Upgrade to Pro ($1.45 Lifetime) 🔒", "fr" to "Passer à Pro (1,45 $ À vie) 🔒", "es" to "Actualizar a Pro ($1.45 De por vida) 🔒"),
        "pro_one_time_desc" to mapOf("ar" to "شراء لمرة واحدة فقط مدى الحياة بسعر 1.45$ عبر متجر Google Play In-App Billing", "en" to "One-time purchase lifetime access for $1.45 via Google Play In-App Billing", "fr" to "Achat unique accès à vie pour 1,45 $ via Google Play", "es" to "Compra única acceso de por vida por $1.45 vía Google Play"),
        "pro_lifetime_price_badge" to mapOf("ar" to "1.45$ مدى الحياة فقط", "en" to "$1.45 Lifetime Only", "fr" to "1,45 $ À vie seulement", "es" to "$1.45 De por vida solamente"),
        "pro_feature_no_ads" to mapOf("ar" to "تجربة خالية تماماً من الإعلانات", "en" to "100% Ad-Free Experience", "fr" to "Expérience 100% sans publicité", "es" to "Experiencia 100% libre de anuncios"),
        "pro_feature_no_ads_desc" to mapOf("ar" to "تصفح سريع وبدون أي مضايقات أو إعلانات", "en" to "Clean, fast browsing with zero ad interruptions", "fr" to "Navigation fluide sans aucune interruption", "es" to "Navegación limpia sin interrupciones"),
        "pro_feature_reports" to mapOf("ar" to "تصدير التقارير بصيغ Excel و PDF", "en" to "Export Reports in Excel & PDF", "fr" to "Exporter Rapports en Excel & PDF", "es" to "Exportar Informes en Excel y PDF"),
        "pro_feature_reports_desc" to mapOf("ar" to "توليد ملفات وتقارير مالية احترافية لمشاركتها وحفظها", "en" to "Generate professional financial files to share & backup", "fr" to "Générez des rapports financiers professionnels", "es" to "Genere archivos financieros profesionales"),
        "pro_feature_themes" to mapOf("ar" to "تخصيص كامل للألوان والثيمات المميزة", "en" to "Custom Themes & Color Customization", "fr" to "Thèmes & Personnalisation des couleurs", "es" to "Temas y Personalización de colores"),
        "pro_feature_themes_desc" to mapOf("ar" to "حرية اختيار لون التطبيق والثيم المناسب لك", "en" to "Full freedom to choose your primary app theme colors", "fr" to "Liberté totale de choisir la couleur de votre thème", "es" to "Libertad total para elegir los colores del tema"),
        "pro_feature_sms" to mapOf("ar" to "قراءة وتتبع الرسائل البنكية تلقائياً", "en" to "Automatic Bank SMS Reading & Sync", "fr" to "Lecture Automatique des SMS Bancaires", "es" to "Lectura Automática de SMS Bancarios"),
        "pro_feature_sms_desc" to mapOf("ar" to "قراءة جميع المعاملات البنكية من بداية الشهر فوراً", "en" to "Scan & sync bank SMS transactions from month start", "fr" to "Numérisation et synchro des SMS bancaires", "es" to "Escaneo y sincro de SMS bancarios"),
        "pro_feature_ai" to mapOf("ar" to "اقتراحات وتوجيهات الذكاء الاصطناعي", "en" to "AI Savings Suggestions & Insights", "fr" to "Conseils & Suggestions IA d'Épargne", "es" to "Sugerencias e Insights de IA para Ahorro"),
        "pro_feature_ai_desc" to mapOf("ar" to "تحليلات مخصصة واقتراحات بالذكاء الاصطناعي لزيادة ادخارك", "en" to "Personalized AI financial insights to maximize savings", "fr" to "Analyse IA personnalisée pour maximiser vos économies", "es" to "Análisis de IA personalizado para maximizar el ahorro"),
        "pro_buy_now_btn" to mapOf("ar" to "اشتر الآن ($1.45 مدى الحياة)", "en" to "Buy Now ($1.45 Lifetime)", "fr" to "Acheter Maintenant (1,45 $ À vie)", "es" to "Comprar Ahora ($1.45 De por vida)"),
        "pro_has_promo_code" to mapOf("ar" to "هل لديك كود ترويجي؟", "en" to "Have a Promo Code?", "fr" to "Avez-vous un code promo ?", "es" to "¿Tienes un código promocional?"),
        "pro_promo_placeholder" to mapOf("ar" to "أدخل الكود الترويجي هنا...", "en" to "Enter promo code here...", "fr" to "Entrez le code promo ici...", "es" to "Ingrese el código promocional aquí..."),
        "pro_apply_btn" to mapOf("ar" to "تفعيل الكود", "en" to "Apply Code", "fr" to "Activer", "es" to "Aplicar"),
        "pro_google_play_unavailable" to mapOf("ar" to "خدمة الشراء عبر Google Play غير متوفرة حالياً، يرجى استخدام الكود الترويجي من الإعدادات للتفعيل.", "en" to "Google Play purchase service is currently unavailable. Please use the promo code from Settings to activate.", "fr" to "Le service d'achat Google Play est indisponible. Veuillez utiliser un code promo dans les paramètres.", "es" to "El servicio de compra de Google Play no está disponible. Utilice el código promocional en la configuración."),
        "pro_purchase_success_toast" to mapOf("ar" to "تم الشراء وتفعيل النسخة الكاملة مدى الحياة بنجاح! 🎉", "en" to "Purchase completed! Pro Lifetime access activated! 🎉", "fr" to "Achat réussi ! Accès Pro à vie activé ! 🎉", "es" to "¡Compra completada! Acceso Pro de por vida activado! 🎉"),
        "pro_locked_feature_msg" to mapOf("ar" to "هذه الميزة متوفرة حصرياً في النسخة الكاملة (Pro).", "en" to "This feature is available exclusively in the Pro Version.", "fr" to "Cette fonctionnalité est exclusive à la version Pro.", "es" to "Esta función es exclusiva de la Versión Pro."),

        // Guest Mode & Notifications & Settings Organization
        "guest_mode_continue" to mapOf("ar" to "المتابعة كـ ضيف (Guest Mode)", "en" to "Continue as Guest", "fr" to "Continuer en tant qu'invité", "es" to "Continuar como invitado"),
        "guest_badge" to mapOf("ar" to "حساب ضيف (مُحتفظ محلياً 📱)", "en" to "Guest Account (Local Only 📱)", "fr" to "Compte Invité (Local uniquement 📱)", "es" to "Cuenta de Invitado (Solo local 📱)"),
        "guest_cloud_sync_prompt" to mapOf("ar" to "تنبيه: أنت تستخدم وضع الضيف. لحماية بياناتك الماليّة وفواتيرك من الضياع عند استبدال الهاتف أو حذف التطبيق، يُنصح بتسجيل الدخول بحساب Google.", "en" to "Notice: You are in Guest Mode. To prevent loss of financial data, sign in with Google.", "fr" to "Avis: Vous êtes en mode invité. Connectez-vous avec Google pour protéger vos données.", "es" to "Aviso: Está en modo invitado. Inicie sesión con Google para proteger sus datos."),
        "guest_exit_dialog_title" to mapOf("ar" to "تنبيه وضع الضيف ⚠️", "en" to "Guest Mode Warning ⚠️", "fr" to "Avertissement Mode Invité ⚠️", "es" to "Advertencia Modo Invitado ⚠️"),
        "guest_exit_dialog_desc" to mapOf("ar" to "أنت تستخدم التطبيق كـ ضيف. لحماية فواتيرك وبياناتك من الضياع عند حذف التطبيق، يُنصح بتسجيل الدخول بحساب Google. هل ترغب بالتسجيل الآن أم الخروج؟", "en" to "You are using Guest Mode. To protect your receipts and data from loss, log in with Google. Do you want to sign in now or exit?", "fr" to "Vous utilisez le mode invité. Pour protéger vos données, connectez-vous à Google. Voulez-vous vous connecter ou quitter?", "es" to "Está usando el modo invitado. Para proteger sus datos, inicie sesión en Google. ¿Desea iniciar sesión o salir?"),
        "guest_exit_signin_btn" to mapOf("ar" to "تسجيل الدخول بـ Google", "en" to "Sign In with Google", "fr" to "Connexion avec Google", "es" to "Iniciar sesión con Google"),
        "guest_exit_exit_btn" to mapOf("ar" to "خروج من التطبيق", "en" to "Exit App", "fr" to "Quitter l'application", "es" to "Salir de la aplicación"),
        "guest_exit_cancel_btn" to mapOf("ar" to "متابعة الاستخدام", "en" to "Continue Using", "fr" to "Poursuivre", "es" to "Continuar usando"),
        "notifications_daily_title" to mapOf("ar" to "تنبيهات المصاريف اليومية", "en" to "Daily Expense Reminders", "fr" to "Rappels Quotidiens de Dépenses", "es" to "Recordatorios Diarios de Gastos"),
        "notifications_daily_desc" to mapOf("ar" to "إرسال إشعار تذكيري يومي لتسجيل المصاريف والحفاظ على ميزانيتك", "en" to "Send daily reminder notifications to log expenses and maintain budget", "fr" to "Envoyer un rappel quotidien pour enregistrer vos dépenses", "es" to "Enviar recordatorio diario para registrar gastos"),
        "notifications_time_picker_title" to mapOf("ar" to "تحديد وقت التذكير اليومي", "en" to "Select Daily Reminder Time", "fr" to "Heure du Rappel Quotidien", "es" to "Hora del Recordatorio Diario"),
        "notifications_time_label" to mapOf("ar" to "وقت التذكير اليومي:", "en" to "Daily Reminder Time:", "fr" to "Heure du rappel:", "es" to "Hora del recordatorio:"),
        "settings_section_account" to mapOf("ar" to "1. الحساب والنسخ الاحتياطي", "en" to "1. Account & Backup", "fr" to "1. Compte & Sauvegarde", "es" to "1. Cuenta y Copia de seguridad"),
        "settings_card_1" to mapOf("ar" to "1. الحساب والنسخ الاحتياطي", "en" to "1. Account & Backup", "fr" to "1. Compte & Sauvegarde", "es" to "1. Cuenta y Copia de seguridad"),
        "settings_card_2" to mapOf("ar" to "2. الاشتراك والكود الترويجي", "en" to "2. Subscription & Promo Code", "fr" to "2. Abonnement & Code Promo", "es" to "2. Suscripción y Código Promocional"),
        "settings_card_3" to mapOf("ar" to "3. التنبيهات والأمان", "en" to "3. Notifications & Security", "fr" to "3. Notifications & Sécurité", "es" to "3. Notificaciones y Seguridad"),
        "settings_card_4" to mapOf("ar" to "4. المظهر واللغة", "en" to "4. Appearance & Language", "fr" to "4. Apparence & Langue", "es" to "4. Apariencia e Idioma"),
        "settings_card_5" to mapOf("ar" to "5. الراتب وحول التطبيق", "en" to "5. Salary & About App", "fr" to "5. Salaire & À propos", "es" to "5. Salario y Acerca de"),
        "settings_section_subscription" to mapOf("ar" to "2. الاشتراك والترقية", "en" to "2. Subscription & Upgrade", "fr" to "2. Abonnement & Mise à niveau", "es" to "2. Suscripción y Actualización"),
        "settings_section_notifications_appearance" to mapOf("ar" to "3. التنبيهات والمظهر", "en" to "3. Notifications & Appearance", "fr" to "3. Notifications & Apparence", "es" to "3. Notificaciones y Apariencia"),
        "settings_section_about" to mapOf("ar" to "4. عن التطبيق والدعم", "en" to "4. About App & Support", "fr" to "4. À propos & Support", "es" to "4. Acerca de y Soporte"),

        // SMS Parser Dynamic Localization
        "sms_parser_bank" to mapOf("ar" to "بنك", "en" to "Bank", "fr" to "Banque", "es" to "Banco"),
        "sms_parser_bank_sms" to mapOf("ar" to "رسالة بنكية (SMS)", "en" to "Bank SMS", "fr" to "SMS Banque", "es" to "SMS Banco"),
        "sms_parser_deposit" to mapOf("ar" to "إيداع بنكي", "en" to "Bank Deposit", "fr" to "Dépôt bancaire", "es" to "Depósito bancario"),
        "sms_parser_expense" to mapOf("ar" to "مصروف", "en" to "Expense", "fr" to "Dépense", "es" to "Gasto"),
        "sms_parser_purchases" to mapOf("ar" to "مشتريات", "en" to "Purchases", "fr" to "Achats", "es" to "Compras"),
        "sms_parser_transfer" to mapOf("ar" to "تحويل", "en" to "Transfer", "fr" to "Virement", "es" to "Transferencia"),
        "sms_parser_unconfirmed" to mapOf("ar" to "غير مؤكدة", "en" to "Unconfirmed", "fr" to "Non confirmé", "es" to "No confirmado"),
        "sms_parser_unconfirmed_note" to mapOf(
            "ar" to "غير مؤكدة - التقاط تلقائي عبر SMS (%s) - يرجى المراجعة",
            "en" to "Unconfirmed - Auto-captured via SMS (%s) - Please review",
            "fr" to "Non confirmé - Capturé par SMS (%s) - Veuillez vérifier",
            "es" to "No confirmado - Capturado por SMS (%s) - Por favor revise"
        ),

        // Sharing Transactions Report
        "share_report_header" to mapOf(
            "ar" to "📋 تقرير المعاملات المحددة من تطبيق وَقَر (WAFER):",
            "en" to "📋 Selected Transactions Report from Wafer App:",
            "fr" to "📋 Rapport des Transactions Sélectionnées de Wafer :",
            "es" to "📋 Informe de Transacciones Seleccionadas de Wafer:"
        ),
        "share_amount_label" to mapOf("ar" to "المبلغ", "en" to "Amount", "fr" to "Montant", "es" to "Monto"),
        "share_category_label" to mapOf("ar" to "الفئة", "en" to "Category", "fr" to "Catégorie", "es" to "Categoría"),
        "share_date_label" to mapOf("ar" to "التاريخ", "en" to "Date", "fr" to "Date", "es" to "Fecha"),
        "share_notes_label" to mapOf("ar" to "ملاحظات", "en" to "Notes", "fr" to "Remarques", "es" to "Notas"),
        "share_total_income" to mapOf("ar" to "📊 إجمالي الإيداعات", "en" to "📊 Total Income", "fr" to "📊 Total Revenus", "es" to "📊 Total Ingresos"),
        "share_total_expense" to mapOf("ar" to "📊 إجمالي المصاريف", "en" to "📊 Total Expenses", "fr" to "📊 Total Dépenses", "es" to "📊 Total Gastos"),
        "share_net_balance" to mapOf("ar" to "💰 الصافي", "en" to "💰 Net Balance", "fr" to "💰 Solde Net", "es" to "💰 Saldo Neto"),

        // Google Gate & Onboarding & Biometrics
        "google_gate_welcome" to mapOf("ar" to "مرحباً بك في وَفِّر", "en" to "Welcome to Wafer", "fr" to "Bienvenue sur Wafer", "es" to "Bienvenido a Wafer"),
        "google_gate_tagline" to mapOf("ar" to "إدارة المصروفات، الميزانية الذكية والتوفير", "en" to "Expense Management, Smart Budget & Savings", "fr" to "Gestion des Dépenses, Budget Intelligent & Épargne", "es" to "Gestión de Gastos, Presupuesto Inteligente y Ahorro"),
        "google_gate_mandatory_note" to mapOf("ar" to "تسجيل الدخول إجباري لبدء الاستخدام:", "en" to "Sign-in required to begin:", "fr" to "Connexion requise pour commencer :", "es" to "Inicio de sesión requerido para comenzar:"),
        "google_gate_f1_title" to mapOf("ar" to "حماية أمان بياناتك", "en" to "Data Security Protection", "fr" to "Protection Sécurisée des Données", "es" to "Protección de Seguridad de Datos"),
        "google_gate_f1_desc" to mapOf("ar" to "ربط سجلاتك بملف شخصي مشفّر وآمن", "en" to "Link your records to an encrypted & secure profile", "fr" to "Liez vos enregistrements à un profil chiffré et sécurisé", "es" to "Vincule sus registros a un perfil encriptado y seguro"),
        "google_gate_f2_title" to mapOf("ar" to "مزامنة سحابية تلقائية", "en" to "Automatic Cloud Sync", "fr" to "Synchronisation Nuage Automatique", "es" to "Sincronización Automática en la Nube"),
        "google_gate_f2_desc" to mapOf("ar" to "استرجاع مصروفاتك وميزانياتك في أي وقت", "en" to "Retrieve your expenses and budgets anytime", "fr" to "Récupérez vos dépenses et budgets à tout moment", "es" to "Recupere sus gastos y presupuestos en cualquier momento"),
        "google_gate_f3_title" to mapOf("ar" to "دخول آمن وسريع بضغطة زر", "en" to "One-Tap Fast Secure Login", "fr" to "Connexion Rapide et Sécurisée", "es" to "Inicio de Sesión Rápido y Seguro"),
        "google_gate_f3_desc" to mapOf("ar" to "عبر حساب Google الرسمي دون الحاجة لكلمة مرور", "en" to "Via official Google Account without password", "fr" to "Via compte Google officiel sans mot de passe", "es" to "Vía cuenta oficial de Google sin contraseña"),
        "onboarding_google_signin" to mapOf("ar" to "تسجيل الدخول باستخدام Google", "en" to "Sign in with Google", "fr" to "Se connecter avec Google", "es" to "Iniciar sesión con Google"),
        "onboarding_skip_guest" to mapOf("ar" to "تخطي والدخول كزائر", "en" to "Skip & Continue as Guest", "fr" to "Passer et Continuer comme Invité", "es" to "Omitir y Continuar como Invitado"),

        "onboarding_p1_title" to mapOf("ar" to "إدارة الراتب والميزانية الشهرية", "en" to "Monthly Salary & Budget Management", "fr" to "Gestion du Salaire Mensuel et du Budget", "es" to "Gestión de Salario Mensual y Presupuesto"),
        "onboarding_p1_desc" to mapOf("ar" to "تحكم كامل بالراتب الشهري وتصنيف مصروفاتك بدقة لتحقيق التوفير وتفادي الديون.", "en" to "Full control over monthly salary and precise expense categorization for savings and debt avoidance.", "fr" to "Contrôle total sur le salaire mensuel et catégorisation précise pour économiser.", "es" to "Control total del salario mensual y categorización precisa para ahorrar."),
        "onboarding_p2_title" to mapOf("ar" to "تنبيهات ذكية للميزانيات", "en" to "Smart Budget Alerts", "fr" to "Alertes Budgétaires Intelligentes", "es" to "Alertas Presupuestarias Inteligentes"),
        "onboarding_p2_desc" to mapOf("ar" to "إشعارات فورية وتنبيهات مخصصة عند الاقتراب أو تجاوز السقف المحدد لكل فئة.", "en" to "Instant notifications and custom alerts when approaching or exceeding category limits.", "fr" to "Notifications instantanées et alertes personnalisées lors de l'approche des limites.", "es" to "Notificaciones instantáneas y alertas personalizadas al acercarse a los límites."),
        "onboarding_p3_title" to mapOf("ar" to "تقارير بيانية وتتبع المصروفات", "en" to "Visual Reports & Expense Tracking", "fr" to "Rapports Visuels & Suivi des Dépenses", "es" to "Informes Visuales y Seguimiento de Gastos"),
        "onboarding_p3_desc" to mapOf("ar" to "رسوم بيانية تحليلية واضحة لمتابعة مصروفاتك وإدارة ميزانيتك بذكاء.", "en" to "Clear analytical charts to track spending and manage budgets smartly.", "fr" to "Graphiques analytiques clairs pour suivre vos dépenses et gérer vos budgets.", "es" to "Gráficos analíticos claros para seguir gastos y gestionar presupuestos."),
        "onboarding_p4_title" to mapOf("ar" to "مزامنة سحابية وحماية بالبصمة", "en" to "Cloud Sync & Biometric Protection", "fr" to "Synchro Nuage & Protection Biométrique", "es" to "Sincronización en Nube y Protección Biométrica"),
        "onboarding_p4_desc" to mapOf("ar" to "نسخ احتياطي مشفر محلياً ومزامنة آمنة عبر أجهزتك مع حماية بصمة اليد.", "en" to "Locally encrypted backups, secure cloud sync, and fingerprint security.", "fr" to "Sauvegarde chiffrée locale, synchro nuage sécurisée et empreinte digitale.", "es" to "Copia de seguridad encriptada, sincronización segura y huella digital."),
        "onboarding_next" to mapOf("ar" to "التالي", "en" to "Next", "fr" to "Suivant", "es" to "Siguiente"),

        "biometric_title" to mapOf("ar" to "تطبيق وَفِّر مقفل للخصوصية", "en" to "Wafer App Privacy Lock", "fr" to "Verrou de Confidentialité Wafer", "es" to "Bloqueo de Privacidad de Wafer"),
        "biometric_subtitle" to mapOf("ar" to "يرجى المصادقة ببصمة اليد أو رمز الأمان للوصول لبياناتك المالية", "en" to "Please authenticate with fingerprint or passcode to access your financial data", "fr" to "Veuillez vous authentifier par empreinte ou code pour accéder aux données", "es" to "Autentíquese con huella o código para acceder a sus datos"),
        "biometric_btn" to mapOf("ar" to "المصادقة ببصمة الأصبع / رمز الأمان الآن", "en" to "Authenticate with Fingerprint / Passcode Now", "fr" to "Authentification par Empreinte / Code Maintenant", "es" to "Autenticar con Huella / Código Ahora"),

        "pref_setup_title" to mapOf("ar" to "أوشكت على الوصول!", "en" to "Almost There!", "fr" to "Presque Terminé !", "es" to "¡Casi Listo!"),
        "pref_setup_subtitle" to mapOf("ar" to "يرجى تحديد تفضيلاتك الأساسية لتجربة مالية مخصصة", "en" to "Please set your basic preferences for a tailored financial experience", "fr" to "Veuillez définir vos préférences de base pour une expérience financière personnalisée", "es" to "Configure sus preferencias básicas para una experiencia financiera personalizada"),

        // Salary Cycle Settings & Preview Strings
        "settings_salary_cycle_title" to mapOf(
            "ar" to "الجدولة الشهرية وتاريخ نزول الراتب",
            "en" to "Monthly Schedule & Payday Date",
            "fr" to "Calendrier Mensuel & Date de Paie",
            "es" to "Calendario Mensual y Fecha de Pago"
        ),
        "settings_salary_cycle_subtitle" to mapOf(
            "ar" to "تحديد الراتب ويوم النزول لحساب الدورة المالية الشهرية تلقائياً",
            "en" to "Set salary and payday to auto-calculate monthly cycle",
            "fr" to "Définir le salaire et la date pour calculer le cycle mensuel",
            "es" to "Establecer salario y fecha para calcular el ciclo mensual"
        ),
        "settings_net_salary_label" to mapOf(
            "ar" to "مبلغ الراتب الشهري الصافي (%s)",
            "en" to "Net Monthly Salary Amount (%s)",
            "fr" to "Montant du Salaire Mensuel Net (%s)",
            "es" to "Monto del Salario Mensual Neto (%s)"
        ),
        "settings_payday_selection" to mapOf(
            "ar" to "اختيار يوم نزول الراتب بحرية (من 1 إلى 31):",
            "en" to "Select Payday Date freely (1 to 31):",
            "fr" to "Choisir le jour de paie (1 à 31) :",
            "es" to "Seleccionar día de pago (1 a 31):"
        ),
        "settings_decrement_day" to mapOf("ar" to "تقليل اليوم", "en" to "Decrease Day", "fr" to "Diminuer le jour", "es" to "Disminuir día"),
        "settings_increment_day" to mapOf("ar" to "زيادة اليوم", "en" to "Increase Day", "fr" to "Augmenter le jour", "es" to "Aumentar día"),
        "settings_payday_date_desc" to mapOf(
            "ar" to "تاريخ نزول الراتب الشهري",
            "en" to "Monthly Salary Payday Date",
            "fr" to "Date de Versement du Salaire Mensuel",
            "es" to "Fecha de Cobro del Salario Mensual"
        ),
        "settings_payday_direct_input" to mapOf(
            "ar" to "أو أدخل رقم اليوم مباشرة (1 - 31)",
            "en" to "Or enter day number directly (1 - 31)",
            "fr" to "Ou saisissez directement le jour (1 - 31)",
            "es" to "O ingrese el día directamente (1 - 31)"
        ),
        "settings_cycle_range_title" to mapOf(
            "ar" to "نطاق الدورة الحالية والمعالجة التلقائية:",
            "en" to "Current Cycle Range & Auto Processing:",
            "fr" to "Plage du Cycle Actuel et Traitement Automatique :",
            "es" to "Rango del Ciclo Actual y Procesamiento Automático:"
        ),
        "settings_cycle_note_month_end" to mapOf(
            "ar" to "💡 ملاحظة: في الأشهر ذات 28 أو 30 يوماً، تحسب الدورة تلقائياً حتى اليوم الأخير من الشهر عند تحديد يوم %d.",
            "en" to "💡 Note: In months with 28 or 30 days, cycle automatically extends to the last day of the month when day %d is selected.",
            "fr" to "💡 Remarque : Dans les mois de 28 ou 30 jours, le cycle s'étend automatiquement au dernier jour lors de la sélection du jour %d.",
            "es" to "💡 Nota: En meses de 28 o 30 días, el ciclo se extiende automáticamente al último día al seleccionar el día %d."
        ),
        "settings_cycle_note_regular" to mapOf(
            "ar" to "💡 يحسب نطاق الدورة المالية تلقائياً من يوم %d إلى اليوم السابق لنزول الراتب القادم.",
            "en" to "💡 The financial cycle range is automatically calculated from day %d to the day before the next payday.",
            "fr" to "💡 La plage du cycle financier est calculée automatiquement du jour %d au jour précédant la prochaine paie.",
            "es" to "💡 El rango del ciclo financiero se calcula automáticamente desde el día %d hasta el día anterior al próximo pago."
        ),
        "settings_salary_saved_toast" to mapOf(
            "ar" to "تم حفظ إعدادات الراتب والدورة الشهرية بنجاح",
            "en" to "Salary and monthly cycle settings saved successfully",
            "fr" to "Paramètres du salaire et du cycle enregistrés avec succès",
            "es" to "Ajustes de salario y ciclo guardados con éxito"
        ),
        "settings_save_salary_cycle_btn" to mapOf(
            "ar" to "حفظ وتطبيق الدورة المالية",
            "en" to "Save & Apply Financial Cycle",
            "fr" to "Enregistrer et Appliquer le Cycle Financier",
            "es" to "Guardar y Aplicar Ciclo Financiero"
        ),

        // Theme Customization Strings
        "settings_theme_title" to mapOf(
            "ar" to "مظهر وتصميم التطبيق",
            "en" to "App Theme & Appearance",
            "fr" to "Apparence et Thème",
            "es" to "Apariencia y Tema"
        ),
        "settings_theme_mode" to mapOf(
            "ar" to "نمط الشاشة:",
            "en" to "Theme Mode:",
            "fr" to "Mode de Thème :",
            "es" to "Modo de Tema:"
        ),
        "theme_mode_system" to mapOf("ar" to "تلقائي (النظام)", "en" to "System Default", "fr" to "Système", "es" to "Predeterminado"),
        "theme_mode_dark" to mapOf("ar" to "داكن", "en" to "Dark", "fr" to "Sombre", "es" to "Oscuro"),
        "theme_mode_light" to mapOf("ar" to "فاتح", "en" to "Light", "fr" to "Clair", "es" to "Claro"),

        "theme_emerald" to mapOf("ar" to "زمردي", "en" to "Emerald", "fr" to "Émeraude", "es" to "Esmeralda"),
        "theme_blue" to mapOf("ar" to "أزرق", "en" to "Blue", "fr" to "Bleu", "es" to "Azul"),
        "theme_purple" to mapOf("ar" to "بنفسجي", "en" to "Purple", "fr" to "Violet", "es" to "Púrpura"),
        "theme_orange" to mapOf("ar" to "برتقالي", "en" to "Orange", "fr" to "Orange", "es" to "Naranja"),
        "theme_gold" to mapOf("ar" to "ذهبي", "en" to "Gold", "fr" to "Or", "es" to "Dorado"),
        "theme_pink" to mapOf("ar" to "وردي", "en" to "Pink", "fr" to "Rose", "es" to "Rosa"),
        "theme_turquoise" to mapOf("ar" to "فيروزي", "en" to "Turquoise", "fr" to "Turquoise", "es" to "Turquesa"),
        "theme_cyan" to mapOf("ar" to "سماوي", "en" to "Cyan", "fr" to "Cyan", "es" to "Cian"),

        // Biometrics Toasts & Prompts
        "biometric_prompt_title" to mapOf("ar" to "تفعيل القفل بالبصمة", "en" to "Enable Fingerprint Lock", "fr" to "Activer le Verrouillage par Empreinte", "es" to "Habilitar Bloqueo por Huella"),
        "biometric_prompt_subtitle" to mapOf(
            "ar" to "يرجى تأكيد بصمة الأصبع أو رمز الأمان لتفعيل الحماية",
            "en" to "Please confirm fingerprint or security code to enable protection",
            "fr" to "Veuillez confirmer l'empreinte ou le code de sécurité",
            "es" to "Confirme la huella o el código de seguridad"
        ),
        "biometric_enabled_toast" to mapOf(
            "ar" to "تم تفعيل الحماية بالبصمة بنجاح",
            "en" to "Fingerprint lock enabled successfully",
            "fr" to "Verrouillage par empreinte activé avec succès",
            "es" to "Bloqueo por huella habilitado con éxito"
        ),
        "biometric_disabled_toast" to mapOf(
            "ar" to "تم إلغاء تفعيل القفل بالبصمة",
            "en" to "Fingerprint lock disabled",
            "fr" to "Verrouillage par empreinte désactivé",
            "es" to "Bloqueo por huella deshabilitado"
        ),

        // Exporting & Backups
        "settings_exporting_report" to mapOf(
            "ar" to "جاري إنشاء وتجهيز التقرير...",
            "en" to "Generating and preparing report...",
            "fr" to "Génération du rapport en cours...",
            "es" to "Generando y preparando el informe..."
        ),
        "settings_backup_title" to mapOf(
            "ar" to "إدارة النسخ الاحتياطية",
            "en" to "Backup Management",
            "fr" to "Gestion des Sauvegardes",
            "es" to "Gestión de Copias de Seguridad"
        ),
        "settings_backup_subtitle" to mapOf(
            "ar" to "تصدير، استعادة مشفرة عبر ملفات الجهاز، وإعادة ضبط البيانات",
            "en" to "Export, encrypted restore via device files, and data reset",
            "fr" to "Exportation, restauration chiffrée via fichiers et réinitialisation",
            "es" to "Exportación, restauración encriptada y restablecimiento"
        ),
        "settings_export_json_file" to mapOf("ar" to "تصدير ملف .json", "en" to "Export .json File", "fr" to "Exporter Fichier .json", "es" to "Exportar Archivo .json"),
        "settings_restore_file" to mapOf("ar" to "استعادة ملف", "en" to "Restore File", "fr" to "Restaurer Fichier", "es" to "Restaurar Archivo"),
        "settings_paste_json" to mapOf("ar" to "لصق JSON", "en" to "Paste JSON", "fr" to "Coller JSON", "es" to "Pegar JSON"),
        "settings_delete_reset" to mapOf("ar" to "حذف / إعادة ضبط", "en" to "Delete / Reset", "fr" to "Supprimer / Réinitialiser", "es" to "Eliminar / Restablecer"),
        "settings_sms_listener_title" to mapOf(
            "ar" to "قارئ الرسائل البنكية (SMS Listener)",
            "en" to "Bank SMS Listener",
            "fr" to "Lecteur SMS Bancaires",
            "es" to "Lector de SMS Bancarios"
        ),
        "settings_sms_listener_subtitle" to mapOf(
            "ar" to "التقاط وعرض المصاريف البنكية تلقائياً فور ورود الرسالة",
            "en" to "Auto-capture and display bank expenses as soon as SMS arrives",
            "fr" to "Capture automatique et affichage des dépenses dès réception du SMS",
            "es" to "Captura automática y visualización de gastos al recibir el SMS"
        ),
        "settings_json_code_label" to mapOf("ar" to "كود النسخة الاحتياطية (JSON)", "en" to "JSON Backup Code", "fr" to "Code de Sauvegarde JSON", "es" to "Código de Copia JSON"),
        "settings_clear_dialog_title" to mapOf("ar" to "تأكيد حذف البيانات وإعادة الضبط", "en" to "Confirm Data Deletion & Reset", "fr" to "Confirmer la Suppression et Réinitialisation", "es" to "Confirmar Eliminación y Restablecimiento"),
        "settings_clear_dialog_desc" to mapOf(
            "ar" to "هل أنت متاكد من إتمام مسح المعاملات المحفوظة وحذف النسخ الاحتياطية المحلية؟\n\nهذا الإجراء سيقوم بحذف بيانات السجل من الجهاز ولا يمكن التراجع عنه.",
            "en" to "Are you sure you want to clear saved transactions and delete local backups?\n\nThis action will erase log data from device and cannot be undone.",
            "fr" to "Êtes-vous sûr de vouloir effacer les transactions et supprimer les sauvegardes ?\n\nCette action est irréversible.",
            "es" to "¿Está seguro de que desea borrar las transacciones y eliminar las copias de seguridad?\n\nEsta acción no se puede deshacer."
        ),
        "settings_clear_toast" to mapOf(
            "ar" to "تم مسح البيانات وحذف النسخ الاحتياطية بنجاح",
            "en" to "Data and backups cleared successfully",
            "fr" to "Données et sauvegardes supprimées avec succès",
            "es" to "Datos y copias eliminados con éxito"
        ),
        "settings_clear_confirm_btn" to mapOf(
            "ar" to "تأكيد الحذف النهائي",
            "en" to "Confirm Permanent Deletion",
            "fr" to "Confirmer la Suppression Définitive",
            "es" to "Confirmar Eliminación Permanente"
        ),

        // Currency Display Labels
        "curr_jod" to mapOf("ar" to "د.أ (الأردن)", "en" to "JOD (Jordan)", "fr" to "JOD (Jordanie)", "es" to "JOD (Jordania)"),
        "curr_usd" to mapOf("ar" to "$ (USD)", "en" to "$ (USD)", "fr" to "$ (USD)", "es" to "$ (USD)"),
        "curr_eur" to mapOf("ar" to "€ (EUR)", "en" to "€ (EUR)", "fr" to "€ (EUR)", "es" to "€ (EUR)"),
        "curr_sar" to mapOf("ar" to "ر.س (السعودية)", "en" to "SAR (Saudi Arabia)", "fr" to "SAR (Arabie Saoudite)", "es" to "SAR (Arabia Saudita)"),
        "curr_aed" to mapOf("ar" to "د.إ (الإمارات)", "en" to "AED (UAE)", "fr" to "AED (Émirats)", "es" to "AED (EAU)"),
        "curr_kwd" to mapOf("ar" to "د.ك (الكويت)", "en" to "KWD (Kuwait)", "fr" to "KWD (Koweït)", "es" to "KWD (Kuwait)"),
        "curr_egp" to mapOf("ar" to "ج.م (مصر)", "en" to "EGP (Egypt)", "fr" to "EGP (Égypte)", "es" to "EGP (Egipto)"),
        "curr_qar" to mapOf("ar" to "ر.ق (قطر)", "en" to "QAR (Qatar)", "fr" to "QAR (Qatar)", "es" to "QAR (Catar)"),
        "curr_bhd" to mapOf("ar" to "د.ب (البحرين)", "en" to "BHD (Bahrain)", "fr" to "BHD (Bahreïn)", "es" to "BHD (Bahréin)"),
        "curr_omr" to mapOf("ar" to "ر.ع (عُمان)", "en" to "OMR (Oman)", "fr" to "OMR (Oman)", "es" to "OMR (Omán)"),

        "curr_label_jod" to mapOf("ar" to "د.أ - دينار أردني", "en" to "JOD - Jordanian Dinar", "fr" to "JOD - Dinar jordanien", "es" to "JOD - Dinar jordano"),
        "curr_label_usd" to mapOf("ar" to "$ - دولار أمريكي", "en" to "USD - US Dollar", "fr" to "USD - Dollar américain", "es" to "USD - Dólar estadounidense"),
        "curr_label_eur" to mapOf("ar" to "€ - يورو أوروبي", "en" to "EUR - Euro", "fr" to "EUR - Euro", "es" to "EUR - Euro"),
        "curr_label_sar" to mapOf("ar" to "ر.س - ريال سعودي", "en" to "SAR - Saudi Riyal", "fr" to "SAR - Riyal saoudien", "es" to "SAR - Riyal saudí"),
        "curr_label_aed" to mapOf("ar" to "د.إ - درهم إماراتي", "en" to "AED - UAE Dirham", "fr" to "AED - Dirham EAU", "es" to "AED - Dírham EAU"),
        "curr_label_kwd" to mapOf("ar" to "د.ك - دينار كويتي", "en" to "KWD - Kuwaiti Dinar", "fr" to "KWD - Dinar koweïtien", "es" to "KWD - Dinar kuwaití"),
        "curr_label_egp" to mapOf("ar" to "ج.م - جنيه مصري", "en" to "EGP - Egyptian Pound", "fr" to "EGP - Livre égyptienne", "es" to "EGP - Libra egipcia"),
        "curr_label_qar" to mapOf("ar" to "ر.ق - ريال قطري", "en" to "QAR - Qatari Riyal", "fr" to "QAR - Riyal qatari", "es" to "QAR - Riyal qatarí"),
        "curr_label_bhd" to mapOf("ar" to "د.ب - دينار بحريني", "en" to "BHD - Bahraini Dinar", "fr" to "BHD - Dinar bahreïni", "es" to "BHD - Dinar bahreiní"),
        "curr_label_omr" to mapOf("ar" to "ر.ع - ريال عماني", "en" to "OMR - Omani Rial", "fr" to "OMR - Rial omanais", "es" to "OMR - Rial omaní"),

        // Additional Refactored Strings & Dialog Keys
        "optional_label" to mapOf("ar" to "(اختياري)", "en" to "(Optional)", "fr" to "(Optionnel)", "es" to "(Opcional)"),
        "notes_optional" to mapOf("ar" to "الملاحظات (اختياري)", "en" to "Notes (Optional)", "fr" to "Notes (Optionnel)", "es" to "Notas (Opcional)"),
        "categories_name" to mapOf("ar" to "اسم الفئة", "en" to "Category Name", "fr" to "Nom de la catégorie", "es" to "Nombre de la categoría"),
        "categories_unrestricted_placeholder" to mapOf("ar" to "0.0 (مفتوح / غير محدد)", "en" to "0.0 (Unlimited / Unset)", "fr" to "0.0 (Illimité / Non défini)", "es" to "0.0 (Ilimitado / Sin definir)"),
        "payment_sms_bank" to mapOf("ar" to "رسالة بنكية", "en" to "Bank SMS", "fr" to "SMS Banque", "es" to "SMS Banco"),
        "tx_placeholder" to mapOf("ar" to "مثال: حليب، بنزين، فاتورة الكهرباء...", "en" to "e.g., Milk, Fuel, Electricity bill...", "fr" to "ex. Lait, Carburant, Facture d'électricité...", "es" to "ej., Leche, Gasolina, Factura de luz..."),
        "tx_untitled" to mapOf("ar" to "معاملة بدون عنوان", "en" to "Untitled Transaction", "fr" to "Transaction sans titre", "es" to "Transacción sin título"),
        "cloud_sync_title" to mapOf("ar" to "المزامنة السحابية (Cloud Sync)", "en" to "Cloud Sync", "fr" to "Synchronisation Cloud", "es" to "Sincronización en la Nube"),
        "cloud_sync_guest_subtitle" to mapOf("ar" to "غير مفعلة لوضع الضيف - سجل دخولك بالضغط هنا", "en" to "Disabled for Guest Mode - Sign in here", "fr" to "Désactivé en Mode Invité - Connectez-vous ici", "es" to "Desactivado en Modo Invitado - Inicie sesión aquí"),
        "cloud_sync_auto_subtitle" to mapOf("ar" to "تزامن تلقائي مع حسابك في جوجل", "en" to "Auto-sync with your Google account", "fr" to "Synchronisation automatique avec Google", "es" to "Sincronización automática con tu cuenta de Google"),
        "cloud_sync_restored_success" to mapOf("ar" to "تم استرجاع بياناتك السحابية بنجاح", "en" to "Your cloud data has been successfully restored", "fr" to "Vos données cloud ont été restaurées avec succès", "es" to "Tus datos de la nube se han restaurado con éxito"),
        "sync_now_btn" to mapOf("ar" to "مزامنة الآن", "en" to "Sync Now", "fr" to "Synchroniser", "es" to "Sincronizar Ahora"),
        "about_app_desc" to mapOf("ar" to "تطبيق وَفِّر لإدارة المصاريف والميزانية الشخصية الذكية", "en" to "Wafer app for smart personal budget and expense management", "fr" to "Application Wafer pour la gestion intelligente du budget personnel", "es" to "Aplicación Wafer para la gestión inteligente del presupuesto personal"),
        "salary_payday_label" to mapOf("ar" to "يوم نزول الراتب في الشهر", "en" to "Monthly Payday Date", "fr" to "Jour de paie du mois", "es" to "Día de pago del mes"),
        "clear_data_btn" to mapOf("ar" to "مسح كافة البيانات وإعادة الضبط", "en" to "Clear All Data & Reset", "fr" to "Effacer Toutes les Données", "es" to "Borrar Todos los Datos"),
        "clear_data_dialog_title" to mapOf("ar" to "تأكيد مسح كافة البيانات ⚠️", "en" to "Confirm Data Reset ⚠️", "fr" to "Confirmer la Réinitialisation ⚠️", "es" to "Confirmar Restablecimiento ⚠️"),
        "clear_data_dialog_desc" to mapOf("ar" to "هل أنت تأكد من رغبتك في مسح جميع البيانات المحلية وتصفير التطبيق؟ لن تتمكن من استعادتها إلا من نسخة احتياطية.", "en" to "Are you sure you want to clear all local data and reset the app? You won't be able to restore it without a backup.", "fr" to "Êtes-vous sûr de vouloir effacer toutes les données locales ? Récupération possible uniquement via sauvegarde.", "es" to "¿Está seguro de que desea borrar todos los datos locales? Solo podrá restaurarlos con una copia de seguridad."),
        "clear_data_confirm_btn" to mapOf("ar" to "نعم، امسح كل شيء", "en" to "Yes, Clear Everything", "fr" to "Oui, Tout Effacer", "es" to "Sí, Borrar Todo"),
        "goals_overall_progress" to mapOf("ar" to "إجمالي التقدم في جميع الأهداف", "en" to "Overall Progress Across Goals", "fr" to "Progrès Global sur les Objectifs", "es" to "Progreso General en los Objetivos"),
        "goals_empty_title" to mapOf("ar" to "لم تقم بإنشاء أي هدف ادخاري بعد.", "en" to "You haven't created any savings goals yet.", "fr" to "Vous n'avez pas encore créé d'objectif d'épargne.", "es" to "Aún no has creado ningún objetivo de ahorro."),
        "goals_empty_subtitle" to mapOf("ar" to "حدد هدفاً مالياً (مثل: دفعة أولى لمنزل، شراء سيارة، صندوق طوارئ) لمتابعة تقدمك بسهولة.", "en" to "Set a financial goal (e.g. house deposit, new car, emergency fund) to easily track your progress.", "fr" to "Définissez un objectif financier (ex. apport maison, voiture, fonds d'urgence) pour suivre vos progrès.", "es" to "Establece un objetivo financiero (ej. enganche de casa, auto nuevo, fondo de emergencia) para rastrear tu progreso."),
        "goals_completed_badge" to mapOf("ar" to "مكتمل", "en" to "Completed", "fr" to "Terminé", "es" to "Completado"),
        "goals_target_date" to mapOf("ar" to "الموعد المستهدف", "en" to "Target Date", "fr" to "Date Cible", "es" to "Fecha Objetivo")
    )

    fun getString(key: String, lang: String): String {
        val keyMap = stringsMap[key] ?: return key
        return keyMap[lang] ?: keyMap["en"] ?: keyMap["ar"] ?: key
    }
}
