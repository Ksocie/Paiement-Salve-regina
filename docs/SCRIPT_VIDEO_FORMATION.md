# 🎬 Script & Storyboard Officiel – Vidéo de Formation Salve Regina PWA

**Application :** Chorale Salve Regina – Plateforme Digitale & Gestion Financière  
**Format :** Vidéo de formation pratique (Screen recording + Voix off)  
**Résolution recommandée :** 1080p (1920x1080) ou 4K, 60 fps  
**Durée estimée :** 5 minutes 30 secondes  
**Cible :** Trésoriers, Administrateurs de la paroisse, Choristes et Donateurs  

---

## 📋 Sommaire des Séquences

| Séquence | Titre du Module | Durée | Rôle concerné |
| :--- | :--- | :--- | :--- |
| **01** | Introduction & Présentation générale | 0:00 - 0:45 | Tout public |
| **02** | Effectuer un Versement / Don en Mobile Money | 0:45 - 2:00 | Donateurs & Choristes |
| **03** | Connexion Sécurisée & Gestion des Rôles (JWT) | 2:00 - 2:45 | Trésoriers & Admin |
| **04** | Tableau de Bord & Traçabilité des Encaissements | 2:45 - 3:45 | Trésoriers |
| **05** | Enregistrement & Justification des Décaissements | 3:45 - 4:45 | Trésoriers |
| **06** | Clôture de Caisse, Export & Conclusion | 4:45 - 5:30 | Équipe de Gestion |

---

## Séquence 01 : Introduction & Présentation (0:00 – 0:45)

### 🖥️ Visuel à l'écran
- **0:00 - 0:15 :** Animation d'ouverture avec le logo officiel de la Chorale Salve Regina sur fond bleu marial (#1a365d) et doré (#d69e2e). Affichage du titre : *"Guide Pratique – Application Chorale Salve Regina"*.
- **0:15 - 0:30 :** Vue plein écran sur smartphone et desktop de la page d'accueil de la PWA (`https://salveregina.ci`). Curseur montrant l'icône de raccourci "Installer l'application".
- **0:30 - 0:45 :** Zoom sur les 3 piliers : Collecte Mobile Money (Wave, Orange, MTN, Moov), Traçabilité totale, Clôture automatisée.

### 🎙️ Voix Off (Narration)
> *"Bienvenue dans ce guide vidéo officiel de l'application de la Chorale Salve Regina.*  
> *Conçue pour moderniser la gestion de notre communauté paroissiale, cette solution permet à chaque fidèle d'effectuer ses contributions en toute simplicité via Mobile Money, tout en offrant à l'équipe de trésorerie un contrôle financier transparent et rigoureux.*  
> *Dans cette vidéo, nous allons découvrir ensemble comment utiliser l'application au quotidien, que vous soyez choriste, donateur ou membre du bureau de la trésorerie."*

---

## Séquence 02 : Versement Mobile Money en Ligne (0:45 – 2:00)

### 🖥️ Visuel à l'écran
- **0:45 - 1:00 :** Navigateur affichant le formulaire public de versement (`/versement`).
  - L'utilisateur sélectionne son nom dans la liste des choristes ou saisit son nom/prénom.
  - Sélection de la rubrique : *Cotisation Mensuelle*, *Projet Uniforme* ou *Don d'offrande*.
- **1:00 - 1:25 :** Saisie du montant (ex: 5 000 FCFA). Sélection du mode de paiement : logo **Wave** et **Orange Money**.
- **1:25 - 1:45 :** Simulation de la redirection vers la passerelle sécurisée CinetPay / TouchPay, validation sur le mobile.
- **1:45 - 2:00 :** Retour sur l'application avec affichage du **Reçu Digital instantané** : numéro de transaction, date, heure, QR Code de contrôle et bouton "Télécharger le reçu".

### 🎙️ Voix Off (Narration)
> *"Commençons par l'expérience donateur. Pour faire un versement, accédez à l'application depuis votre téléphone ou votre ordinateur.*  
> *Sélectionnez simplement votre nom ou renseignez vos coordonnées, choisissez la rubrique concernée – par exemple votre cotisation mensuelle ou une contribution pour l'uniforme – puis saisissez le montant.*  
> *Choisissez votre opérateur Mobile Money habituel : Wave, Orange Money, MTN ou Moov.*  
> *Dès la confirmation sur votre téléphone, votre reçu officiel est généré instantanément avec un identifiant unique et son QR Code.*  
> *Finis les reçus papier perdus, votre participation est validée à la seconde près dans les comptes de la chorale."*

---

## Séquence 03 : Connexion Sécurisée & Rôles JWT (2:00 – 2:45)

### 🖥️ Visuel à l'écran
- **2:00 - 2:15 :** Clic sur le cadenas discret en bas de page pour ouvrir l'espace Trésorerie (`/connexion`).
- **2:15 - 2:30 :** Saisie des identifiants :
  - Démonstration avec le profil Trésorier (`tresorerie` / code PIN).
  - Démonstration avec le profil Super-Administrateur (`admin` / `Admin@2026`).
- **2:30 - 2:45 :** Zoom sur le bandeau de session sécurisée. Explication visuelle du token JWT actif et de l'indicateur d'état connecté.

### 🎙️ Voix Off (Narration)
> *"Passons maintenant à l'espace d'administration et de trésorerie.*  
> *L'accès est protégé par le protocole Spring Security avec jeton JWT chiffré et mots de passe hachés en BCrypt.*  
> *Deux niveaux d'accès sont définis :*  
> *Le profil Trésorier, qui gère les flux quotidiens de caisse et de banque.*  
> *Et le profil Administrateur, qui dispose de privilèges étendus pour la gestion des comptes utilisateurs et la configuration.*  
> *Une fois authentifié, votre session reste active de manière sécurisée tant que vous travaillez sur le tableau de bord."*

---

## Séquence 04 : Tableau de Bord & Traçabilité des Recettes (2:45 – 3:45)

### 🖥️ Visuel à l'écran
- **2:45 - 3:05 :** Affichage du Dashboard Trésorerie.
  - Cartes d'indicateurs clés : Total Encaissé du mois, Solde Caisse Espèces, Solde Compte Wave, Solde Compte Bancaire.
- **3:05 - 3:25 :** Défilement du tableau des encaissements en direct.
  - Utilisation de la barre de recherche : filtre par nom de choriste, par rubrique ou par période.
  - Clic sur un bouton d'exportation Excel / PDF.
- **3:25 - 3:45 :** Zoom sur la fonction de validation manuelle pour les versements réglés en espèces lors des répétitions du samedi.

### 🎙️ Voix Off (Narration)
> *"Le tableau de bord de trésorerie est le cœur financier de la chorale.*  
> *Dès votre connexion, vous visualisez en direct le solde consolidé, ainsi que la répartition exacte entre les comptes Mobile Money, la caisse d'espèces et le compte bancaire.*  
> *Chaque versement effectué en ligne apparaît immédiatement dans le journal avec son statut vérifié.*  
> *Pour les cotisations perçues en main propre lors des répétitions, le trésorier peut les enregistrer directement en un clic, garantissant ainsi qu'aucun franc n'échappe à la comptabilité.*  
> *D'un simple clic, vous pouvez exporter l'ensemble des données pour vos rapports paroissiaux."*

---

## Séquence 05 : Enregistrement des Décaissements (3:45 – 4:45)

### 🖥️ Visuel à l'écran
- **3:45 - 4:05 :** Navigation vers l'onglet "Décaissements / Dépenses".
- **4:05 - 4:25 :** Clic sur "Nouveau Décaissement".
  - Saisie du motif : *Achat partitions et pupitres de chant*.
  - Saisie du montant : *35 000 FCFA*.
  - Choix du compte source : *Caisse Espèces Trésorier*.
  - Renseignement du bénéficiaire et ajout de la référence de la facturette / pièce justificative.
- **4:25 - 4:45 :** Validation du formulaire. Affichage immédiat du débit sur la caisse, recalcul instantané du solde restant.

### 🎙️ Voix Off (Narration)
> *"La transparence financière repose également sur la maîtrise des dépenses.*  
> *Dans le menu Décaissements, vous enregistrez chaque sortie de fonds avec son motif précis : achat de matériel liturgique, frais de transport, collation ou impressions.*  
> *Vous spécifiez le compte débité, le bénéficiaire et la référence de la pièce justificative.*  
> *Le solde de caisse est instantanément mis à jour, empêchant tout écart ou dépense non documentée.*  
> *Chaque dépense porte le tampon numérique de son auteur pour une responsabilité sans faille."*

---

## Séquence 06 : Clôture de Caisse, Rapports & Conclusion (4:45 – 5:30)

### 🖥️ Visuel à l'écran
- **4:45 - 5:05 :** Présentation du module de clôture de caisse hebdomadaire ou mensuelle.
  - Rapprochement automatique : Total des entrées - Total des sorties = Solde théorique vs Comptage physique.
  - Génération du procès-verbal de caisse.
- **5:05 - 5:20 :** Bouton de déconnexion sécurisée. Retour à la page d'accueil avec affichage du contact du support technique.
- **5:20 - 5:30 :** Écran final : logo de la chorale, devise *"Chanter, c'est prier deux fois"* (Saint Augustin), QR code pour télécharger l'application et URL d'accès.

### 🎙️ Voix Off (Narration)
> *"En fin de semaine ou lors de l'assemblée générale, la clôture de caisse permet de valider la concordance parfaite entre le solde théorique et les espèces en coffre.*  
> *Le système édite un rapport complet prêt pour le comité de gestion et le Curé de la paroisse.*  
> *Avec l'application Salve Regina, notre chorale se dote d'un outil digne, moderne et transparent au service de notre mission d'évangélisation par le chant liturgique.*  
> *Merci pour votre engagement, et bonne utilisation de votre plateforme !"*

---

## 🛠️ Instructions pour la prise de vue & l'enregistrement

1. **Préparation des données démo :**
   - Utiliser des profils fictifs (ex: `Kouassi Yao Marc`, `Koffi Marie`).
   - Pré-remplir 3 ou 4 transactions Mobile Money récentes avec montants réalistes (ex: 5 000 FCFA, 10 000 FCFA).
2. **Paramètres d'enregistrement :**
   - Masquer les barres d'outils de développement et favoris du navigateur.
   - Activer le surlignage jaune du curseur pour guider le regard de l'utilisateur.
   - Voix : enregistrer avec un micro propre (gain à -6dB), débit calme, articulation soignée.
