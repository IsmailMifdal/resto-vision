-- Mot de passe provisoire donné à la mise en service d'un site : à remplacer à la première connexion.
ALTER TABLE rv_user ADD COLUMN IF NOT EXISTS must_change_password boolean NOT NULL DEFAULT false;
