-- librosparroquiales.address definition

-- Drop table

-- DROP TABLE librosparroquiales.address;

CREATE TABLE librosparroquiales.address (
    id serial4 NOT NULL,
    city varchar(255) NULL,
    country varchar(255) NULL,
    door varchar(255) NULL,
    floor varchar(255) NULL,
    postal_code varchar(255) NULL,
    province varchar(255) NULL,
    street_name varchar(255) NULL,
    street_number varchar(255) NULL,
    CONSTRAINT address_pkey PRIMARY KEY (id)
);


-- librosparroquiales.baptism_authorization definition

-- Drop table

-- DROP TABLE librosparroquiales.baptism_authorization;

CREATE TABLE librosparroquiales.baptism_authorization (
    father_authorization bool NULL,
    full_authorization bool NULL,
    godfather_authorization bool NULL,
    godmather_authorization bool NULL,
    id serial4 NOT NULL,
    mather_authorization bool NULL,
    signature_date date NULL,
    image_authorization bytea NULL,
    CONSTRAINT baptism_authorization_pkey PRIMARY KEY (id)
);


-- librosparroquiales.image definition

-- Drop table

-- DROP TABLE librosparroquiales.image;

CREATE TABLE librosparroquiales.image (
    id serial4 NOT NULL,
    mime_type varchar(255) NULL,
    photo_small bytea NOT NULL,
    photo_tiny bytea NOT NULL,
    CONSTRAINT image_pkey PRIMARY KEY (id)
);


-- librosparroquiales.person definition

-- Drop table

-- DROP TABLE librosparroquiales.person;

CREATE TABLE librosparroquiales.person (
    birthday date NULL,
    gender bpchar(1) NOT NULL,
    id serial4 NOT NULL,
    married bool NOT NULL,
    person_type varchar(31) NOT NULL,
    "name" varchar(255) NULL,
    nickname varchar(255) NULL,
    surname1 varchar(255) NULL,
    surname2 varchar(255) NULL,
    CONSTRAINT person_gender_check CHECK ((gender = ANY (ARRAY['M'::bpchar, 'F'::bpchar, 'N'::bpchar]))),
    CONSTRAINT person_pkey PRIMARY KEY (id)
);


-- librosparroquiales.baptismal_candidate definition

-- Drop table

-- DROP TABLE librosparroquiales.baptismal_candidate;

CREATE TABLE librosparroquiales.baptismal_candidate (
    active bool NULL,
    address_id int4 NULL,
    id serial4 NOT NULL,
    person_data int4 NULL,
    birth_location varchar(255) NULL,
    birthday date NULL,
    CONSTRAINT baptismal_candidate_person_data_key UNIQUE (person_data),
    CONSTRAINT baptismal_candidate_pkey PRIMARY KEY (id),
    CONSTRAINT fk4x2ld88m9amq0fvta3v5g9y12 FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id),
    CONSTRAINT fkm7sxtcqmieuenqftjwjb0go7s FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales.email_account definition

-- Drop table

-- DROP TABLE librosparroquiales.email_account;

CREATE TABLE librosparroquiales.email_account (
    id serial4 NOT NULL,
    person_id int4 NOT NULL,
    email_account varchar(255) NULL,
    CONSTRAINT email_account_pkey PRIMARY KEY (id),
    CONSTRAINT fkgghgflgpm40klea9owddachtr FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales.mobile_number definition

-- Drop table

-- DROP TABLE librosparroquiales.mobile_number;

CREATE TABLE librosparroquiales.mobile_number (
    id serial4 NOT NULL,
    person_id int4 NOT NULL,
    mobile_number varchar(255) NULL,
    CONSTRAINT mobile_number_pkey PRIMARY KEY (id),
    CONSTRAINT fkle22sm5xuim6vc2xv6smb0rd4 FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales.parish definition

-- Drop table

-- DROP TABLE librosparroquiales.parish;

CREATE TABLE librosparroquiales.parish (
    address_id int4 NOT NULL,
    id serial4 NOT NULL,
    "name" varchar(255) NULL,
    nif varchar(255) NULL,
    tfno varchar(255) NULL,
    CONSTRAINT parish_pkey PRIMARY KEY (id),
    CONSTRAINT fk9174k5hgsiilr4o9jsli5whog FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id)
);


-- librosparroquiales.parish_priest definition

-- Drop table

-- DROP TABLE librosparroquiales.parish_priest;

CREATE TABLE librosparroquiales.parish_priest (
    active bool NULL,
    end_date date NULL,
    id serial4 NOT NULL,
    init_date date NULL,
    parish_id int4 NOT NULL,
    person_data int4 NULL,
    nif varchar(255) NULL,
    CONSTRAINT parish_priest_person_data_key UNIQUE (person_data),
    CONSTRAINT parish_priest_pkey PRIMARY KEY (id),
    CONSTRAINT fkhecshgd9qbcyhta09vgc6ccp FOREIGN KEY (parish_id) REFERENCES librosparroquiales.parish(id),
    CONSTRAINT fkr4twsr5pjs8umi8i7lyx1pa86 FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales."relative" definition

-- Drop table

-- DROP TABLE librosparroquiales."relative";

CREATE TABLE librosparroquiales."relative" (
    address_id int4 NULL,
    id serial4 NOT NULL,
    person_data int4 NULL,
    relative_type varchar(31) NOT NULL,
    birth_location varchar(255) NULL,
    nif varchar(255) NULL,
    CONSTRAINT relative_person_data_key UNIQUE (person_data),
    CONSTRAINT relative_pkey PRIMARY KEY (id),
    CONSTRAINT fk687xbifus0h72glfo87i1sf0u FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id),
    CONSTRAINT fkiexwlm8g0tyvpqabjojlnl94p FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales.social_user definition

-- Drop table

-- DROP TABLE librosparroquiales.social_user;

CREATE TABLE librosparroquiales.social_user (
    email_verified bool NULL,
    id serial4 NOT NULL,
    person_id int4 NOT NULL,
    email varchar(255) NULL,
    image_url varchar(255) NULL,
    iss varchar(255) NULL,
    "name" varchar(255) NULL,
    provider varchar(255) NULL,
    provider_id varchar(255) NULL,
    upn varchar(255) NULL,
    user_id varchar(255) NULL,
    CONSTRAINT social_user_pkey PRIMARY KEY (id),
    CONSTRAINT fkedwltg04qikracvkgoqnxailn FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id)
);


-- librosparroquiales.baptism_request definition

-- Drop table

-- DROP TABLE librosparroquiales.baptism_request;

CREATE TABLE librosparroquiales.baptism_request (
    appointment date NULL,
    candidate int4 NULL,
    celebrated bool NULL,
    father_grandfather_id int4 NULL,
    father_grandmother_id int4 NULL,
    father_id int4 NULL,
    godfather_id int4 NULL,
    godmother_id int4 NULL,
    id serial4 NOT NULL,
    mother_grandfather_id int4 NULL,
    mother_grandmother_id int4 NULL,
    mother_id int4 NULL,
    request_date date NULL,
    minister_id int4 NULL,
    common_address bool DEFAULT true NULL,
    book int4 NULL,
    "number" int4 NULL,
    sheet int4 NULL,
    CONSTRAINT baptism_request_candidate_key UNIQUE (candidate),
    CONSTRAINT baptism_request_pkey PRIMARY KEY (id),
    CONSTRAINT fk6fsmyhqni07r3sjcw6lxn4uvr FOREIGN KEY (mother_grandfather_id) REFERENCES librosparroquiales."relative"(id),
    CONSTRAINT fk6x5e7p6wljdj6spklbmyfnwre FOREIGN KEY (father_grandfather_id) REFERENCES librosparroquiales."relative"(id),
    CONSTRAINT fk9720lnkphro7caofavlo3b2fb FOREIGN KEY (godmother_id) REFERENCES librosparroquiales.person(id),
    CONSTRAINT fkdjkifi7pgaa8erydmf3ed2six FOREIGN KEY (mother_id) REFERENCES librosparroquiales."relative"(id),
    CONSTRAINT fkhrb20p1oofrvjx6vbvo4053ni FOREIGN KEY (candidate) REFERENCES librosparroquiales.baptismal_candidate(id),
    CONSTRAINT fkhwdxpcick09lf12ybvbuf1m5d FOREIGN KEY (father_grandmother_id) REFERENCES librosparroquiales."relative"(id),
    CONSTRAINT fkirv9qvhc3801qehq9jbereyoy FOREIGN KEY (mother_grandmother_id) REFERENCES librosparroquiales."relative"(id),
    CONSTRAINT fkjcyob6c1orh22rxo5w55c84m8 FOREIGN KEY (godfather_id) REFERENCES librosparroquiales.person(id),
    CONSTRAINT fkku0oisxmgycuwn143lvtinp1x FOREIGN KEY (minister_id) REFERENCES librosparroquiales.person(id),
    CONSTRAINT fknrkc3ld77y9eln8i774g5ut6h FOREIGN KEY (father_id) REFERENCES librosparroquiales."relative"(id)
);