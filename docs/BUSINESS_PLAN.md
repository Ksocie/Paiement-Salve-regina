# BUSINESS PLAN STRATÉGIQUE & OPÉRATIONNEL
## Solution Digitale de Collecte de Dons, Cotisations & Gouvernance Financière
### Chorale Salve Regina — Paroisse Saint-Jean (Célébration des 20 Ans de Grâce)

---

## 1. Executive Summary (Résumé Exécutif)

### 1.1 La Vision
Faire de la **Chorale Salve Regina** un modèle d'autonomie financière, de transparence et d'excellence organisationnelle au sein des communautés chrétiennes de Côte d'Ivoire et de la sous-région, en digitalisant l'intégralité des flux financiers (cotisations choristes, dons libres des fidèles, fonds de soutien social et mécénat).

### 1.2 L'Opportunité
Les associations religieuses et chorales liturgiques en Afrique subsaharienne mobilisent des millions de FCFA chaque année. Cependant, plus de **90% des collectes s'effectuent encore en espèces**, entraînant :
- Une déperdition de dons (fidèles sans monnaie physique lors des messes ou concerts).
- Une impossibilité pour la diaspora et les bienfaiteurs distants de contribuer instantanément.
- Une charge mentale et comptable écrasante pour les trésorières (cahiers manuels, risques d'erreurs, délais de relance).

### 1.3 La Solution
Une **Progressive Web App (PWA)** mobile-first, sans téléchargement préalable sur les stores, accessible par QR Code ou lien court, intégrant :
- Le paiement direct par **Mobile Money** (Wave, Orange Money, MTN, Moov) via une passerelle sécurisée (GeniusPay).
- La génération immédiate d'un **Reçu Numérique Officiel** scellé et partageable.
- Un portail de gouvernance réservé au Bureau & Trésorerie (contrôle d'accès strict, gestion des décaissements sur solde général et fonds de soutien, export automatisé des bilans au format Excel `.xlsx`).

```mermaid
flowchart LR
    A["Donateur / Choriste"] -->|"Scan QR Code ou Lien"| B["PWA Salve Regina"]
    B -->|"Paiement Mobile Money (Wave / Orange / MTN)"| C["Passerelle GeniusPay"]
    C -->|"Validation Webhook Instantanée"| D["Serveur Spring Boot / PostgreSQL"]
    D -->|"Délivrance immédiate"| E["Reçu Numérique Officiel"]
    D -->|"Consolidation bilans"| F["Back-Office Trésorerie & Export Excel"]
```

---

## 2. Présentation du Projet & Contexte

### 2.1 Identité & Mission
- **Organisation porteuse** : Chorale Salve Regina.
- **Rattachement** : Paroisse Saint-Jean (Archidiocèse d'Abidjan, Côte d'Ivoire).
- **Devise** : *« Qui bene cantat, bis orat »* (Celui qui chante bien prie deux fois).
- **Événement phare 2026** : Célébration du Grand Jubilé des **20 Ans de Grâce** (Concert solennel, album commémoratif, actions caritatives).

### 2.2 Segments d'Utilisateurs Ciblés
1. **Les Choristes Actifs (50 à 120 membres)** :
   - Répartis sur 4 pupitres majeurs (*Soprano, Alto, Ténor, Basse*) + Direction musicale (*Maestro*).
   - Besoins : payer leurs cotisations statutaires, contributions aux uniformes/fiches de chant et alimenter le fonds de secours fraternel.
2. **Les Fidèles Paroissiens & Amis de la Chorale** :
   - Présents lors des célébrations eucharistiques dominicales et des concerts spirituels.
   - Besoins : exprimer leur reconnaissance et soutenir l'évangélisation par le chant liturgique de façon fluide.
3. **La Diaspora & Anciens Choristes** :
   - Résidant à l'étranger (France, États-Unis, Canada) ou dans d'autres villes de Côte d'Ivoire.
   - Besoins : garder un lien vivant avec leur chœur d'origine et financer les projets d'envergure.
4. **Le Bureau Exécutif & Trésorerie** :
   - Besoins : disposer d'une visibilité comptable temps réel, sécuriser les décaissements et rendre compte avec intégrité au Curé et à l'Assemblée générale.

---

## 3. Analyse du Marché & Proposition de Valeur

### 3.1 Analyse Concurrentielle & État des Pratiques

| Critères | Quête / Espèces traditionnelles | Virement bancaire / Chèque | Solution Salve Regina PWA |
| :--- | :--- | :--- | :--- |
| **Friction d'utilisation** | Élevée (nécessite monnaie physique) | Très élevée (RIB, délais, frais) | **Nulle** (Scan QR Code, 30 secondes) |
| **Traçabilité** | Faible (carnets manuscrits) | Bonne mais différée | **Instantanée & Automatisée** |
| **Accessibilité Diaspora** | Impossible sans intermédiaire | Complexe et coûteuse | **Totale** (Lien web direct) |
| **Transparence perçue** | Opaque pour le fidèle | Privée | **Affichage public temps réel** |
| **Reçu / Justificatif** | Inexistant ou coupon papier | Relevé bancaire standard | **Reçu officiel numérique horodaté** |

### 3.2 Avantages Concurrentiels Clés (Moats)
- **Zero App Store Barrier** : Technologie PWA installable sur l'écran d'accueil d'un smartphone en un clic, consommant moins de 2 Mo de mémoire.
- **Conformité culturelle & monétaire** : Intégration native des habitudes de paiement ivoiriennes (Wave et Mobile Money prédominants).
- **Dualité Solidarité / Fonctionnement** : Ségrégation comptable stricte entre le **Solde Général** (logistique, partitions, uniformes, répétitions) et le **Fonds de Soutien** (aide sociale aux membres éprouvés, bourses, santé).

---

## 4. Modèle Économique (Business Model)

### 4.1 Modèle Interne (Périmètre Salve Regina)
L'application fonctionne comme un centre d'optimisation financière et d'autonomie budgétaire :
- **Levier de Collecte (+45% à +65%)** : Captation des dons d'impulsion lors des messes et des concerts grâce au QR Code.
- **Zéro impayé sur cotisations** : Suivi rigoureux par pupitre avec notifications WhatsApp et rappels sans friction.
- **Réduction des coûts administratifs** : Fin des impressions de carnets reçus, fin des erreurs d'imputation manuelle, gain de 15h de travail mensuel pour l'équipe de trésorerie.

### 4.2 Potentiel de Déploiement Externe (Modèle SaaS pour Paroisses & Diocèses)
La technologie développée présente un potentiel de duplication vers d'autres chorales, paroisses et associations confessionnelles :
- **Formule Freemium / Commissionnée** : Prélèvement d'une micro-commission de **1.0% à 1.5%** sur les montants collectés hors cotisations internes.
- **Formule Abonnement Communautaire (SaaS)** : Forfait de **15 000 à 35 000 FCFA / mois** par paroisse ou grand chœur incluant :
  - Nom de domaine et personnalisation visuelle aux couleurs du groupe.
  - Multi-comptes trésoriers et contrôles de sécurité avancés.
  - Module d'exportation comptable automatisée (Excel, PDF, intégration ERP paroissial).
  - Module de billetterie électronique pour concerts et événements spirituels.

```mermaid
flowchart TD
    subgraph Monetisation["Axes de Rentabilisation"]
        A1["Phase 1 : Autonomie Salve Regina"] -->|"Optimisation collectes & dons"| B1["Plein financement du Jubilé 20 Ans"]
        A2["Phase 2 : Diffusion Paroissiale"] -->|"Modèle SaaS / Micro-commission"| B2["Revenus récurrents de maintenance"]
        A3["Phase 3 : Échelle Diocésaine"] -->|"Plateforme centralisée des chorales"| B3["Standardisation de la gestion liturgique"]
    end
```

---

## 5. Architecture Fonctionnelle & Technique

### 5.1 Pile Technologique (Tech Stack)
- **Frontend** : Angular 19 (Standalone Components, Tailwind CSS, Responsive & Mobile-First, PWA Service Worker).
- **Backend** : Spring Boot 4 / Java 21 LTS (Architecture hexagonale, DTOs immuables, validation Jakarta, Apache POI 5.3).
- **Base de données** : PostgreSQL managée (Render Cloud).
- **Passerelle de Paiement** : GeniusPay API (Agrégation Wave, Orange Money, MTN Mobile Money, Moov Money).
- **Sécurité** : Authentification par token chiffré, mots de passe hachés cryptographiquement en SHA-256, contrôles de rôles stricts (`ROLE_ADMIN`, `ROLE_TRESORERIE`).

### 5.2 Matrice des Rôles & Sécurité des Données

```
+-------------------------------------------------------------------------+
|                  RÔLES ET PERMISSIONS D'ACCÈS                          |
+-------------------------------------------------------------------------+
| Rôle             | Faire un Don | Consulter Soldes | Décaissements | Admin |
+------------------+--------------+------------------+---------------+-------+
| Fidèle / Donateur|      OUI     |       NON        |      NON      |  NON  |
| Choriste         |      OUI     |       NON        |      NON      |  NON  |
| Trésorière       |      OUI     |       OUI        |      OUI      |  NON  |
| Administrateur   |      OUI     |       OUI        |      OUI      |  OUI  |
+-------------------------------------------------------------------------+
```

---

## 6. Plan Opérationnel & Roadmap

### 6.1 Jalons de Réalisation (Milestones)

```mermaid
flowchart TD
    M1["Jalon 1 (Terminé) : MVP & Stabilisation
    - PWA Angular + Backend Spring Boot
    - Paiement Mobile Money Wave/Orange/MTN
    - Reçu numérique instantané"] --> M2["Jalon 2 (Terminé) : Gouvernance & Sécurité
    - Authentification par identifiant & mot de passe haché
    - Rôles Admin vs Trésorière étanches
    - Gestion dynamique des rubriques & événements
    - Décaissements sur Solde Général & Fonds Social
    - Export des bilans en format Excel (.xlsx)"]
    M2 --> M3["Jalon 3 (Q1-Q2 2026) : Campagne Jubilé 20 Ans
    - Affichage QR Codes plastifiés sur les bancs de l'église
    - Lancement billetterie & mécénat du grand concert
    - Intégration des donateurs de la diaspora"]
    M3 --> M4["Jalon 4 (Q3-Q4 2026) : Industrialisation & Extension
    - Module SMS / Notifications WhatsApp automatisées
    - Étude de réplication pour les autres chorales paroissiales"]
```

---

## 7. Plan Financier & Prévisions Budgétaires

### 7.1 Structure des Coûts d'Exploitation (OPEX annuel)

| Poste de Dépense | Fréquence | Coût Mensuel estimé | Coût Annuel (FCFA) |
| :--- | :--- | :--- | :--- |
| Hébergement Cloud Web & API (Render) | Mensuel | \$7 (~4 500 FCFA) | 54 000 FCFA |
| Base de Données PostgreSQL Managée | Mensuel | \$7 (~4 500 FCFA) | 54 000 FCFA |
| Nom de Domaine personnalisé (.ci ou .org) | Annuel | - | 15 000 FCFA |
| Commission Passerelle GeniusPay / Mobile Money | Par transaction | ~1.5% à 2.0% | *Variable prélevé à la source* |
| Supports physiques (Kakemonos, QR Codes plastifiés) | Ponctuel | - | 50 000 FCFA |
| **TOTAL CHARGES FIXES ANNUELLES** | | | **~173 000 FCFA** |

### 7.2 Projections de Collectes Financières (Hypothèse Conservatrice)

*Base de calcul : 80 choristes réguliers + 350 bienfaiteurs réguliers + événements exceptionnels du Jubilé.*

| Source de Financement | Volume / Fréquence | Montant Moyen | Collecte Annuelle Prévue |
| :--- | :--- | :--- | :--- |
| **Cotisations ordinaires choristes** | 80 choristes × 12 mois | 2 500 FCFA / mois | 2 400 000 FCFA |
| **Fonds de soutien fraternel** | 80 choristes × 12 mois | 1 000 FCFA / mois | 960 000 FCFA |
| **Dons libres des paroissiens (dimanches)** | ~25 dons / semaine | 2 000 FCFA | 2 600 000 FCFA |
| **Collecte spéciale Concert Jubilé 20 Ans** | Événement unique | Variable | 2 500 000 FCFA |
| **Soutien de la diaspora & Bienfaiteurs d'honneur** | ~20 contributeurs annuels | 50 000 FCFA | 1 000 000 FCFA |
| **TOTAL ESTIMÉ DES COLLECTES ANNUELLES** | | | **9 460 000 FCFA** |

$$ \text{Résultat Net Opérationnel} = \text{Collectes Totales} - \text{Frais de Transaction (1.8\%)} - \text{Charges Fixes} $$
$$ \text{Résultat Net Opérationnel} = 9\,460\,000 - 170\,280 - 173\,000 = \mathbf{9\,116\,720\text{ FCFA}} $$

---

## 8. Analyse des Risques & Stratégie d'Atténuation

| Risque Identifié | Niveau d'Impact | Mesure Préventive Mise en Place |
| :--- | :--- | :--- |
| **Résistance au changement des fidèles âgés** | Moyen | Présence d'aides-choristes formés aux sorties de messe pour assister au premier scan ; maintien du reçu numérique comme gage de confiance immédiat. |
| **Indisponibilité temporaire d'un réseau Mobile Money** | Faible | Multi-opérateurs intégré (Wave, Orange, MTN, Moov) permettant au donateur de basculer instantanément en cas d'incident sur un réseau. |
| **Perte ou vol d'un identifiant trésorière** | Élevé | Ségrégation des rôles : l'Administrateur peut en un clic révoquer le compte ou réinitialiser le mot de passe depuis son interface sans toucher à la base de données. |
| **Coupure réseau Internet dans l'église** | Moyen | Architecture PWA avec cache des assets statiques ; affichage des instructions de paiement hors-ligne si besoin. |

---

## 9. Gouvernance & Modalités de Déploiement

### 9.1 Équipe Projet & Responsabilités
- **Directeur de Projet / Référent Technique** : Supervision du code, maintenance de l'infrastructure Render, gestion des clés d'API de paiement.
- **Président(e) de la Chorale** : Validation des campagnes exceptionnelles, relation avec le Conseil Pastoral Paroissial.
- **Trésorière Principale & Adjointe** : Suivi quotidien des encaissements, exécution des décaissements justifiés, génération des bilans mensuels Excel.
- **Chefs de Pupitres (Soprano, Alto, Ténor, Basse)** : Relais d'onboarding, sensibilisation des choristes lors des répétitions hebdomadaires.

---

## 10. Conclusion & Perspectives d'Avenir

La solution digitale de la **Chorale Salve Regina** dépasse le simple cadre d'un formulaire de paiement : elle pose les fondations d'une **gestion liturgique moderne, transparente et inclusive**. 

En conjuguant l'accessibilité universelle du Mobile Money, l'élégance d'une interface adaptée aux célébrations sacrées et la rigueur d'un back-office certifiable par exports Excel, ce projet garantit le plein rayonnement financier du Jubilé des 20 ans tout en créant un précédent technologique prêt à inspirer l'ensemble des paroisses de Côte d'Ivoire.
