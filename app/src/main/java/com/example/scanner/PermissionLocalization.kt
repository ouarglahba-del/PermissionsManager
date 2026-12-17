package com.example.scanner

import com.example.ui.i18n.AppLanguage

data class LocalizedPair(val primary: String, val secondary: String)

object PermissionLocalization {

    fun filterLabel(filter: PermissionFilter, language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> filter.label
        AppLanguage.ENGLISH -> when (filter) {
            PermissionFilter.ALL -> "All"
            PermissionFilter.RISKY_ONLY -> "Risky First"
            PermissionFilter.ACCESSIBILITY -> "Screen Control"
            PermissionFilter.SMS -> "SMS Messages"
            PermissionFilter.OVERLAY -> "Display Over Apps"
            PermissionFilter.INSTALL_PACKAGES -> "Install Apps"
            PermissionFilter.NOTIFICATIONS -> "Read Notifications"
            PermissionFilter.DEVICE_ADMIN -> "Device Admin"
            PermissionFilter.CAMERA_MIC -> "Camera & Mic"
            PermissionFilter.LOCATION -> "Location"
            PermissionFilter.CONTACTS_CALLS -> "Contacts & Calls"
            PermissionFilter.SIDELOADED -> "Outside Store"
        }
        AppLanguage.FRENCH -> when (filter) {
            PermissionFilter.ALL -> "Toutes"
            PermissionFilter.RISKY_ONLY -> "À risque"
            PermissionFilter.ACCESSIBILITY -> "Contrôle écran"
            PermissionFilter.SMS -> "Messages SMS"
            PermissionFilter.OVERLAY -> "Superposition"
            PermissionFilter.INSTALL_PACKAGES -> "Installer applis"
            PermissionFilter.NOTIFICATIONS -> "Lire notifications"
            PermissionFilter.DEVICE_ADMIN -> "Admin appareil"
            PermissionFilter.CAMERA_MIC -> "Caméra & Micro"
            PermissionFilter.LOCATION -> "Position"
            PermissionFilter.CONTACTS_CALLS -> "Contacts & Appels"
            PermissionFilter.SIDELOADED -> "Hors boutique"
        }
    }

    fun filterExplanation(filter: PermissionFilter, language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> filter.simpleExplanation
        AppLanguage.ENGLISH -> when (filter) {
            PermissionFilter.ALL -> "Shows all apps covered by the current scan mode."
            PermissionFilter.RISKY_ONLY -> "Shows only apps flagged as high risk or needing review due to their permissions."
            PermissionFilter.ACCESSIBILITY -> "Highest-risk permission: reads your screen, taps buttons, and enables remote phone control. Very dangerous unless you completely trust the app."
            PermissionFilter.SMS -> "Apps requesting to read, receive, or send your text messages."
            PermissionFilter.OVERLAY -> "Apps requesting to draw windows on top of other apps."
            PermissionFilter.INSTALL_PACKAGES -> "Apps allowed to install extra apps onto your phone."
            PermissionFilter.NOTIFICATIONS -> "Apps reading incoming notifications like bank codes and messages."
            PermissionFilter.DEVICE_ADMIN -> "Apps holding Device Admin control, making them hard to uninstall until disabled."
            PermissionFilter.CAMERA_MIC -> "Apps requesting access to your camera or microphone."
            PermissionFilter.LOCATION -> "Apps requesting your physical location."
            PermissionFilter.CONTACTS_CALLS -> "Apps requesting access to your contacts or call history."
            PermissionFilter.SIDELOADED -> "Apps installed from external APK files instead of an official app store."
        }
        AppLanguage.FRENCH -> when (filter) {
            PermissionFilter.ALL -> "Affiche toutes les applications couvertes par le filtre actuel."
            PermissionFilter.RISKY_ONLY -> "Affiche uniquement les applis signalées comme risquées ou à vérifier."
            PermissionFilter.ACCESSIBILITY -> "Accès le plus risqué : lit tout l'écran, appuie à votre place et permet le contrôle à distance. Très dangereux sauf confiance totale."
            PermissionFilter.SMS -> "Applis demandant de lire, recevoir ou envoyer vos SMS."
            PermissionFilter.OVERLAY -> "Applis pouvant afficher une fenêtre au-dessus d'autres applis."
            PermissionFilter.INSTALL_PACKAGES -> "Applis autorisées à installer d'autres applications."
            PermissionFilter.NOTIFICATIONS -> "Applis lisant vos notifications entrantes (codes bancaires, messages)."
            PermissionFilter.DEVICE_ADMIN -> "Applis administrateur de l'appareil, difficiles à désinstaller tant qu'actives."
            PermissionFilter.CAMERA_MIC -> "Applis demandant l'accès à la caméra ou au microphone."
            PermissionFilter.LOCATION -> "Applis demandant votre position géographique."
            PermissionFilter.CONTACTS_CALLS -> "Applis accédant à vos contacts ou à l'historique d'appels."
            PermissionFilter.SIDELOADED -> "Applis installées depuis un fichier externe plutôt qu'une boutique officielle."
        }
    }

    fun grantStateShortLabel(state: PermissionGrantState, language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> state.shortLabel
        AppLanguage.ENGLISH -> when (state) {
            PermissionGrantState.GRANTED -> "Active now"
            PermissionGrantState.SPECIAL_UNVERIFIED -> "Check manually"
            PermissionGrantState.NOT_GRANTED -> "Requested, denied"
        }
        AppLanguage.FRENCH -> when (state) {
            PermissionGrantState.GRANTED -> "Actif maintenant"
            PermissionGrantState.SPECIAL_UNVERIFIED -> "Vérifier"
            PermissionGrantState.NOT_GRANTED -> "Demandé, refusé"
        }
    }

    fun grantStateExplanation(state: PermissionGrantState, language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> state.simpleExplanation
        AppLanguage.ENGLISH -> when (state) {
            PermissionGrantState.GRANTED -> "Actually granted permission: you approved it or the system allows this app to use it right now."
            PermissionGrantState.SPECIAL_UNVERIFIED -> "System-controlled special permission: Android hides whether it is ON for other apps, so open its settings to verify."
            PermissionGrantState.NOT_GRANTED -> "Requested but not granted: the app declares it, but cannot use it because you haven't allowed it."
        }
        AppLanguage.FRENCH -> when (state) {
            PermissionGrantState.GRANTED -> "Autorisation réellement accordée : vous l'avez approuvée et l'appli peut l'utiliser maintenant."
            PermissionGrantState.SPECIAL_UNVERIFIED -> "Accès spécial géré par le système : Android cache son état réel, ouvrez les paramètres pour vérifier."
            PermissionGrantState.NOT_GRANTED -> "Demandée mais non accordée : l'appli la liste mais ne peut pas l'utiliser actuellement."
        }
    }

    fun installOriginLabel(origin: InstallOrigin, language: AppLanguage): String = when (language) {
        AppLanguage.ARABIC -> origin.arabicLabel
        AppLanguage.ENGLISH -> when (origin) {
            InstallOrigin.OFFICIAL_STORE -> "Official Store"
            InstallOrigin.SIDELOADED_APK -> "Outside Store (APK)"
            InstallOrigin.SYSTEM -> "System App"
            InstallOrigin.UNKNOWN -> "Unknown Source"
        }
        AppLanguage.FRENCH -> when (origin) {
            InstallOrigin.OFFICIAL_STORE -> "Boutique officielle"
            InstallOrigin.SIDELOADED_APK -> "Hors boutique (APK)"
            InstallOrigin.SYSTEM -> "Appli système"
            InstallOrigin.UNKNOWN -> "Source inconnue"
        }
    }

    fun responsibilityText(category: ResponsibilityCategory, language: AppLanguage): LocalizedPair =
        when (language) {
            AppLanguage.ARABIC -> LocalizedPair(category.arabicTitle, category.arabicSubtitle)
            AppLanguage.ENGLISH -> when (category) {
                ResponsibilityCategory.ACCESSIBILITY -> LocalizedPair(
                    "Phone Screen Control (Remote Access)",
                    "Very dangerous unless completely trusted: reads your screen, taps buttons, and controls your phone remotely"
                )
                ResponsibilityCategory.DEVICE_ADMIN -> LocalizedPair(
                    "Device Admin (Prevent Removal)",
                    "Apps with admin control that resist uninstallation"
                )
                ResponsibilityCategory.OVERLAY -> LocalizedPair(
                    "Display Over Other Apps",
                    "Apps that can show fake login screens over banking apps"
                )
                ResponsibilityCategory.SMS -> LocalizedPair(
                    "Text Messages (SMS)",
                    "Apps reading or receiving bank alerts and verification codes"
                )
                ResponsibilityCategory.NOTIFICATIONS -> LocalizedPair(
                    "Read All Notifications",
                    "Apps reading incoming notifications including secret OTP codes"
                )
                ResponsibilityCategory.INSTALL_PACKAGES -> LocalizedPair(
                    "Install Other Apps",
                    "Apps that can prompt to install extra software on your phone"
                )
                ResponsibilityCategory.LOCATION -> LocalizedPair(
                    "Your Location",
                    "Apps seeing where you are or tracking you in the background"
                )
                ResponsibilityCategory.CAMERA_MIC -> LocalizedPair(
                    "Camera & Microphone",
                    "Apps that can take photos or listen through the microphone"
                )
                ResponsibilityCategory.CONTACTS_CALLS -> LocalizedPair(
                    "Contacts & Call History",
                    "Apps accessing your address book or call logs"
                )
                ResponsibilityCategory.STORAGE_FILES -> LocalizedPair(
                    "Files & Photos",
                    "Apps accessing your photos, videos, and device files"
                )
            }
            AppLanguage.FRENCH -> when (category) {
                ResponsibilityCategory.ACCESSIBILITY -> LocalizedPair(
                    "Contrôle de l'écran à distance",
                    "Très dangereux sauf confiance totale : lit l'écran, appuie à votre place et contrôle l'appareil"
                )
                ResponsibilityCategory.DEVICE_ADMIN -> LocalizedPair(
                    "Admin appareil (Anti-suppression)",
                    "Applis ayant des droits admin difficiles à désinstaller"
                )
                ResponsibilityCategory.OVERLAY -> LocalizedPair(
                    "Superposition d'écran",
                    "Applis pouvant afficher un faux écran sur vos applis bancaires"
                )
                ResponsibilityCategory.SMS -> LocalizedPair(
                    "Messages texte (SMS)",
                    "Applis lisant ou recevant vos alertes et codes bancaires"
                )
                ResponsibilityCategory.NOTIFICATIONS -> LocalizedPair(
                    "Lire toutes les notifications",
                    "Applis lisant vos notifications entrantes et codes secrets"
                )
                ResponsibilityCategory.INSTALL_PACKAGES -> LocalizedPair(
                    "Installer d'autres applis",
                    "Applis pouvant proposer l'installation d'autres logiciels"
                )
                ResponsibilityCategory.LOCATION -> LocalizedPair(
                    "Votre position GPS",
                    "Applis connaissant votre position ou vous suivant en arrière-plan"
                )
                ResponsibilityCategory.CAMERA_MIC -> LocalizedPair(
                    "Caméra et microphone",
                    "Applis pouvant filmer, photographier ou écouter via le micro"
                )
                ResponsibilityCategory.CONTACTS_CALLS -> LocalizedPair(
                    "Contacts et appels",
                    "Applis accédant à votre répertoire ou historique d'appels"
                )
                ResponsibilityCategory.STORAGE_FILES -> LocalizedPair(
                    "Fichiers et photos",
                    "Applis accédant à vos photos, vidéos et fichiers locaux"
                )
            }
        }

    fun permissionText(
        rawName: String,
        arabicTitle: String,
        arabicDescription: String,
        language: AppLanguage
    ): LocalizedPair {
        if (language == AppLanguage.ARABIC) {
            return LocalizedPair(arabicTitle, arabicDescription)
        }
        val enMap = englishPermissions[rawName]
        val frMap = frenchPermissions[rawName]
        return when (language) {
            AppLanguage.ENGLISH -> enMap ?: LocalizedPair(
                "Extra permission: ${rawName.substringAfterLast('.')}",
                "Auxiliary technical permission requested by the app (${rawName.substringAfterLast('.')})."
            )
            AppLanguage.FRENCH -> frMap ?: LocalizedPair(
                "Accès supplémentaire : ${rawName.substringAfterLast('.')}",
                "Permission technique auxiliaire demandée par l'appli (${rawName.substringAfterLast('.')})."
            )
            AppLanguage.ARABIC -> LocalizedPair(arabicTitle, arabicDescription)
        }
    }

    private val englishPermissions: Map<String, LocalizedPair> = mapOf(
        PermissionCatalog.PSEUDO_ACCESSIBILITY to LocalizedPair(
            "Remote Phone Screen Control",
            "Allows reading everything on your screen, tapping buttons, and controlling your phone remotely. Very dangerous unless you completely trust this app."
        ),
        PermissionCatalog.PSEUDO_DEVICE_ADMIN to LocalizedPair(
            "Device Administrator",
            "Prevents easy removal and grants elevated control over your device."
        ),
        PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER to LocalizedPair(
            "Read All Notifications",
            "Can read incoming notifications including bank OTP codes and private messages."
        ),
        "android.permission.SYSTEM_ALERT_WINDOW" to LocalizedPair(
            "Display Over Other Apps",
            "Can draw a fake overlay screen over your banking apps to steal credentials."
        ),
        "android.permission.REQUEST_INSTALL_PACKAGES" to LocalizedPair(
            "Install Other Apps",
            "Can request installing additional apps from outside the official store."
        ),
        "android.permission.INSTALL_PACKAGES" to LocalizedPair(
            "Auto-Install Apps",
            "Privileged capability to install additional packages on your phone."
        ),
        "android.permission.READ_SMS" to LocalizedPair(
            "Read Text Messages (SMS)",
            "Reads your SMS inbox including bank messages and confirmation codes."
        ),
        "android.permission.RECEIVE_SMS" to LocalizedPair(
            "Receive Text Messages (SMS)",
            "Sees every incoming text message as soon as it arrives."
        ),
        "android.permission.SEND_SMS" to LocalizedPair(
            "Send SMS From Your Number",
            "Can send text messages using your phone line without noticing."
        ),
        "android.permission.RECEIVE_MMS" to LocalizedPair(
            "Receive Multimedia Messages",
            "Reads incoming picture and MMS messages."
        ),
        "android.permission.ACCESS_BACKGROUND_LOCATION" to LocalizedPair(
            "Background Location Always",
            "Tracks your physical location even when the app is closed."
        ),
        "android.permission.MANAGE_EXTERNAL_STORAGE" to LocalizedPair(
            "Access All Phone Files",
            "Can read and modify all documents, photos, and files on your storage."
        ),
        "android.permission.PACKAGE_USAGE_STATS" to LocalizedPair(
            "See Which Apps You Open",
            "Monitors which apps you open and how much time you spend in them."
        ),
        "android.permission.CAMERA" to LocalizedPair(
            "Use Camera",
            "Take photos or record video with your phone camera."
        ),
        "android.permission.RECORD_AUDIO" to LocalizedPair(
            "Record Audio (Microphone)",
            "Turn on the microphone to listen or record audio."
        ),
        "android.permission.ACCESS_FINE_LOCATION" to LocalizedPair(
            "Precise Location",
            "Determines your exact GPS location while using the app."
        ),
        "android.permission.ACCESS_COARSE_LOCATION" to LocalizedPair(
            "Approximate Location",
            "Estimates your general city or neighborhood."
        ),
        "android.permission.READ_CONTACTS" to LocalizedPair(
            "Read Contacts",
            "Views names and phone numbers saved in your contacts."
        ),
        "android.permission.WRITE_CONTACTS" to LocalizedPair(
            "Modify Contacts",
            "Adds or edits entries in your address book."
        ),
        "android.permission.READ_CALL_LOG" to LocalizedPair(
            "Read Call History",
            "Sees who you called and who called you."
        ),
        "android.permission.WRITE_CALL_LOG" to LocalizedPair(
            "Modify Call History",
            "Deletes or alters your call log."
        ),
        "android.permission.CALL_PHONE" to LocalizedPair(
            "Make Phone Calls",
            "Places phone calls from your number."
        ),
        "android.permission.ANSWER_PHONE_CALLS" to LocalizedPair(
            "Answer Calls",
            "Accepts or rejects incoming phone calls."
        ),
        "android.permission.READ_PHONE_STATE" to LocalizedPair(
            "Read Call & Phone Status",
            "Checks whether your phone is ringing and basic network info."
        ),
        "android.permission.READ_PHONE_NUMBERS" to LocalizedPair(
            "Read Phone Number",
            "Reads your SIM card phone number."
        ),
        "android.permission.READ_EXTERNAL_STORAGE" to LocalizedPair(
            "Read Files & Photos",
            "Accesses photos and files stored on your phone."
        ),
        "android.permission.WRITE_EXTERNAL_STORAGE" to LocalizedPair(
            "Save Files on Phone",
            "Writes or modifies files in device storage."
        ),
        "android.permission.READ_MEDIA_IMAGES" to LocalizedPair(
            "Access Photos",
            "Views photos stored in your gallery."
        ),
        "android.permission.READ_MEDIA_VIDEO" to LocalizedPair(
            "Access Videos",
            "Views videos stored on your phone."
        ),
        "android.permission.READ_MEDIA_AUDIO" to LocalizedPair(
            "Access Audio Files",
            "Reads music and audio recordings."
        ),
        "android.permission.GET_ACCOUNTS" to LocalizedPair(
            "See Registered Accounts",
            "Views email or Google accounts signed in on your device."
        ),
        "android.permission.WRITE_SETTINGS" to LocalizedPair(
            "Change System Settings",
            "Modifies brightness, volume, or system preferences."
        ),
        "android.permission.POST_NOTIFICATIONS" to LocalizedPair(
            "Show Notifications",
            "Displays alerts in your notification bar."
        ),
        "android.permission.RECEIVE_BOOT_COMPLETED" to LocalizedPair(
            "Run at Startup",
            "Starts automatically when your phone turns on."
        ),
        "android.permission.INTERNET" to LocalizedPair(
            "Internet Access",
            "Uses Wi-Fi or mobile data to connect to the network."
        ),
        "android.permission.ACCESS_NETWORK_STATE" to LocalizedPair(
            "Check Network Status",
            "Checks whether an internet connection is available."
        ),
        "android.permission.ACCESS_WIFI_STATE" to LocalizedPair(
            "Check Wi-Fi Status",
            "Reads basic Wi-Fi connection state."
        ),
        "android.permission.BLUETOOTH" to LocalizedPair(
            "Use Bluetooth",
            "Connects to nearby Bluetooth accessories."
        ),
        "android.permission.BLUETOOTH_CONNECT" to LocalizedPair(
            "Connect Bluetooth Devices",
            "Pairs with headphones or smartwatches."
        ),
        "android.permission.BLUETOOTH_SCAN" to LocalizedPair(
            "Scan Bluetooth Devices",
            "Discovers nearby Bluetooth devices."
        ),
        "android.permission.VIBRATE" to LocalizedPair(
            "Vibrate Phone",
            "Uses vibration for alerts."
        ),
        "android.permission.WAKE_LOCK" to LocalizedPair(
            "Keep Screen Awake",
            "Prevents screen sleep during active use."
        ),
        "android.permission.FOREGROUND_SERVICE" to LocalizedPair(
            "Run Background Service",
            "Runs with a visible status notification."
        ),
        "android.permission.USE_BIOMETRIC" to LocalizedPair(
            "Use Biometrics",
            "Verifies fingerprint or face unlock."
        )
    )

    private val frenchPermissions: Map<String, LocalizedPair> = mapOf(
        PermissionCatalog.PSEUDO_ACCESSIBILITY to LocalizedPair(
            "Contrôle de l'écran à distance",
            "Permet de lire tout l'écran, d'appuyer sur les boutons et de contrôler le téléphone à distance. Très dangereux sauf confiance totale."
        ),
        PermissionCatalog.PSEUDO_DEVICE_ADMIN to LocalizedPair(
            "Administrateur appareil",
            "Empêche la suppression facile et donne un contrôle étendu."
        ),
        PermissionCatalog.PSEUDO_NOTIFICATION_LISTENER to LocalizedPair(
            "Lire toutes les notifications",
            "Peut lire vos notifications entrantes dont les codes bancaires secrets."
        ),
        "android.permission.SYSTEM_ALERT_WINDOW" to LocalizedPair(
            "Superposition d'écran",
            "Peut afficher une fausse fenêtre sur votre appli bancaire pour voler vos codes."
        ),
        "android.permission.REQUEST_INSTALL_PACKAGES" to LocalizedPair(
            "Installer d'autres applis",
            "Peut demander l'installation d'applis hors boutique officielle."
        ),
        "android.permission.INSTALL_PACKAGES" to LocalizedPair(
            "Installation automatique",
            "Capacité avancée d'installer d'autres logiciels."
        ),
        "android.permission.READ_SMS" to LocalizedPair(
            "Lire les SMS",
            "Lit vos SMS reçus, y compris les codes de validation bancaire."
        ),
        "android.permission.RECEIVE_SMS" to LocalizedPair(
            "Recevoir les SMS",
            "Voit chaque nouveau SMS dès son arrivée."
        ),
        "android.permission.SEND_SMS" to LocalizedPair(
            "Envoyer des SMS",
            "Peut envoyer des SMS depuis votre ligne à votre insu."
        ),
        "android.permission.RECEIVE_MMS" to LocalizedPair(
            "Recevoir les MMS",
            "Lit les messages multimédias entrants."
        ),
        "android.permission.ACCESS_BACKGROUND_LOCATION" to LocalizedPair(
            "Position en arrière-plan",
            "Suit votre position même lorsque l'appli est fermée."
        ),
        "android.permission.MANAGE_EXTERNAL_STORAGE" to LocalizedPair(
            "Accès total aux fichiers",
            "Accède à tous vos documents, photos et fichiers en mémoire."
        ),
        "android.permission.PACKAGE_USAGE_STATS" to LocalizedPair(
            "Voir les applis ouvertes",
            "Observe quelles applis vous lancez et pendant combien de temps."
        ),
        "android.permission.CAMERA" to LocalizedPair(
            "Utiliser la caméra",
            "Prendre des photos ou enregistrer des vidéos."
        ),
        "android.permission.RECORD_AUDIO" to LocalizedPair(
            "Enregistrer le son (Micro)",
            "Activer le microphone pour écouter ou enregistrer."
        ),
        "android.permission.ACCESS_FINE_LOCATION" to LocalizedPair(
            "Position précise",
            "Détermine votre position GPS exacte pendant l'utilisation."
        ),
        "android.permission.ACCESS_COARSE_LOCATION" to LocalizedPair(
            "Position approximative",
            "Estime votre ville ou quartier."
        ),
        "android.permission.READ_CONTACTS" to LocalizedPair(
            "Lire les contacts",
            "Consulte les noms et numéros de votre répertoire."
        ),
        "android.permission.WRITE_CONTACTS" to LocalizedPair(
            "Modifier les contacts",
            "Ajoute ou modifie des fiches dans votre carnet d'adresses."
        ),
        "android.permission.READ_CALL_LOG" to LocalizedPair(
            "Lire l'historique d'appels",
            "Voit qui vous avez appelé et qui vous a appelé."
        ),
        "android.permission.WRITE_CALL_LOG" to LocalizedPair(
            "Modifier les appels",
            "Supprime ou modifie le journal d'appels."
        ),
        "android.permission.CALL_PHONE" to LocalizedPair(
            "Passer des appels",
            "Passe des appels téléphoniques depuis votre numéro."
        ),
        "android.permission.ANSWER_PHONE_CALLS" to LocalizedPair(
            "Répondre aux appels",
            "Accepte ou refuse les appels entrants."
        ),
        "android.permission.READ_PHONE_STATE" to LocalizedPair(
            "État du téléphone",
            "Sait quand le téléphone sonne et lit des infos réseau."
        ),
        "android.permission.READ_PHONE_NUMBERS" to LocalizedPair(
            "Lire votre numéro",
            "Lit le numéro de votre carte SIM."
        ),
        "android.permission.READ_EXTERNAL_STORAGE" to LocalizedPair(
            "Lire fichiers et photos",
            "Accède aux photos et fichiers enregistrés."
        ),
        "android.permission.WRITE_EXTERNAL_STORAGE" to LocalizedPair(
            "Enregistrer des fichiers",
            "Écrit ou modifie des fichiers sur le stockage."
        ),
        "android.permission.READ_MEDIA_IMAGES" to LocalizedPair(
            "Accéder aux photos",
            "Affiche les photos de votre galerie."
        ),
        "android.permission.READ_MEDIA_VIDEO" to LocalizedPair(
            "Accéder aux vidéos",
            "Affiche les vidéos enregistrées."
        ),
        "android.permission.READ_MEDIA_AUDIO" to LocalizedPair(
            "Accéder à l'audio",
            "Lit vos musiques et enregistrements."
        ),
        "android.permission.GET_ACCOUNTS" to LocalizedPair(
            "Voir les comptes",
            "Voit les comptes Google ou e-mail liés à l'appareil."
        ),
        "android.permission.WRITE_SETTINGS" to LocalizedPair(
            "Modifier paramètres système",
            "Modifie luminosité, volume ou réglages système."
        ),
        "android.permission.POST_NOTIFICATIONS" to LocalizedPair(
            "Afficher des notifications",
            "Envoie des alertes dans la barre de notification."
        ),
        "android.permission.RECEIVE_BOOT_COMPLETED" to LocalizedPair(
            "Lancer au démarrage",
            "Démarre automatiquement quand le téléphone s'allume."
        ),
        "android.permission.INTERNET" to LocalizedPair(
            "Accès Internet",
            "Utilise le Wi-Fi ou les données mobiles."
        ),
        "android.permission.ACCESS_NETWORK_STATE" to LocalizedPair(
            "État du réseau",
            "Vérifie si une connexion internet est active."
        ),
        "android.permission.ACCESS_WIFI_STATE" to LocalizedPair(
            "État du Wi-Fi",
            "Lit l'état de la connexion Wi-Fi."
        ),
        "android.permission.BLUETOOTH" to LocalizedPair(
            "Utiliser Bluetooth",
            "Connecte des accessoires Bluetooth proches."
        ),
        "android.permission.BLUETOOTH_CONNECT" to LocalizedPair(
            "Connecter appareils Bluetooth",
            "Relie écouteurs ou montre connectée."
        ),
        "android.permission.BLUETOOTH_SCAN" to LocalizedPair(
            "Rechercher Bluetooth",
            "Détecte les appareils Bluetooth à proximité."
        ),
        "android.permission.VIBRATE" to LocalizedPair(
            "Vibreur",
            "Fait vibrer le téléphone pour les alertes."
        ),
        "android.permission.WAKE_LOCK" to LocalizedPair(
            "Maintenir écran allumé",
            "Empêche la mise en veille de l'écran."
        ),
        "android.permission.FOREGROUND_SERVICE" to LocalizedPair(
            "Service en arrière-plan",
            "Fonctionne avec une notification active."
        ),
        "android.permission.USE_BIOMETRIC" to LocalizedPair(
            "Biométrie",
            "Vérifie empreinte digitale ou visage."
        )
    )
}
