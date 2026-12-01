-- Entity
CREATE TABLE account (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,

    CONSTRAINT chk_account_role CHECK (role IN ('USER', 'ADMIN')),
    CONSTRAINT chk_account_username_not_blank CHECK (length(trim(username)) > 0),
    CONSTRAINT chk_account_full_name_not_blank CHECK (length(trim(full_name)) > 0)
);

-- Master Table Entity
CREATE TABLE tag (
    id_tag BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name_tag VARCHAR(50) NOT NULL,

    CONSTRAINT uq_tag_name_tag UNIQUE (name_tag),
    CONSTRAINT chk_name_tag_not_blank CHECK (length(trim(name_tag)) > 0)
);

-- Entity
CREATE TABLE image (
    id_img BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_user BIGINT NOT NULL,
    image BYTEA NOT NULL,
    description VARCHAR(120) NOT NULL,
    likes BIGINT NOT NULL DEFAULT 0,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_image_id_user FOREIGN KEY (id_user)
        REFERENCES account (id)
        ON DELETE CASCADE,
    CONSTRAINT chk_description_not_blank CHECK (length(trim(description)) > 0),
	CONSTRAINT chk_image_likes_non_negative CHECK (likes >= 0)
);

-- Entity
CREATE TABLE image_tag (
    id_img BIGINT NOT NULL,
    id_tag BIGINT NOT NULL,

    CONSTRAINT pk_image_tag PRIMARY KEY (id_img, id_tag),
    CONSTRAINT fk_image_tag_image FOREIGN KEY (id_img)
        REFERENCES image (id_img)
        ON DELETE CASCADE,
    CONSTRAINT fk_image_tag_tag FOREIGN KEY (id_tag)
        REFERENCES tag (id_tag)
        ON DELETE CASCADE
);

-- Entity
CREATE TABLE comment (
    id_comment BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_img BIGINT NOT NULL,
    id_user BIGINT NOT NULL,
    content VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comment_image FOREIGN KEY (id_img)
        REFERENCES image (id_img)
        ON DELETE CASCADE,
    CONSTRAINT fk_comment_id_user FOREIGN KEY (id_user)
        REFERENCES account (id)
        ON DELETE CASCADE,
    CONSTRAINT chk_content_not_blank CHECK (length(trim(content)) > 0)
);
