--
-- PostgreSQL database dump
--

\restrict XrK1fv5Pb2zmEiqlap4RlEv84COy1WdiRK6CxFquLkDMe1cGKLsGFsf4r0L9P1X

-- Dumped from database version 15.2 (Debian 15.2-1.pgdg110+1)
-- Dumped by pg_dump version 18.6

-- Started on 2026-12-01 07:58:45 CET

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'LATIN1';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- TOC entry 6 (class 2615 OID 36645)
-- Name: librosparroquiales; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA librosparroquiales;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 216 (class 1259 OID 39044)
-- Name: address; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.address (
    id integer NOT NULL,
    city character varying(255),
    country character varying(255),
    door character varying(255),
    floor character varying(255),
    postal_code character varying(255),
    province character varying(255),
    street_name character varying(255),
    street_number character varying(255)
);


--
-- TOC entry 215 (class 1259 OID 39043)
-- Name: address_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.address_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3469 (class 0 OID 0)
-- Dependencies: 215
-- Name: address_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.address_id_seq OWNED BY librosparroquiales.address.id;


--
-- TOC entry 220 (class 1259 OID 39062)
-- Name: baptism_authorization; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.baptism_authorization (
    father_authorization boolean,
    full_authorization boolean,
    godfather_authorization boolean,
    godmather_authorization boolean,
    id integer NOT NULL,
    mather_authorization boolean,
    signature_date date,
    image_authorization bytea
);


--
-- TOC entry 219 (class 1259 OID 39061)
-- Name: baptism_authorization_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.baptism_authorization_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3470 (class 0 OID 0)
-- Dependencies: 219
-- Name: baptism_authorization_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.baptism_authorization_id_seq OWNED BY librosparroquiales.baptism_authorization.id;


--
-- TOC entry 222 (class 1259 OID 39071)
-- Name: baptism_request; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.baptism_request (
    appointment date,
    candidate integer,
    celebrated boolean,
    father_grandfather_id integer,
    father_grandmother_id integer,
    father_id integer,
    godfather_id integer,
    godmother_id integer,
    id integer NOT NULL,
    mother_grandfather_id integer,
    mother_grandmother_id integer,
    mother_id integer,
    request_date date,
    minister_id integer,
    common_address boolean DEFAULT true,
    book integer,
    number integer,
    sheet integer
);


--
-- TOC entry 221 (class 1259 OID 39070)
-- Name: baptism_request_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.baptism_request_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3471 (class 0 OID 0)
-- Dependencies: 221
-- Name: baptism_request_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.baptism_request_id_seq OWNED BY librosparroquiales.baptism_request.id;


--
-- TOC entry 218 (class 1259 OID 39053)
-- Name: baptismal_candidate; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.baptismal_candidate (
    active boolean,
    address_id integer,
    id integer NOT NULL,
    person_data integer,
    birth_location character varying(255),
    birthday date
);


--
-- TOC entry 217 (class 1259 OID 39052)
-- Name: baptismal_candidate_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.baptismal_candidate_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3472 (class 0 OID 0)
-- Dependencies: 217
-- Name: baptismal_candidate_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.baptismal_candidate_id_seq OWNED BY librosparroquiales.baptismal_candidate.id;


--
-- TOC entry 224 (class 1259 OID 39080)
-- Name: email_account; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.email_account (
    id integer NOT NULL,
    person_id integer NOT NULL,
    email_account character varying(255)
);


--
-- TOC entry 223 (class 1259 OID 39079)
-- Name: email_account_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.email_account_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3473 (class 0 OID 0)
-- Dependencies: 223
-- Name: email_account_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.email_account_id_seq OWNED BY librosparroquiales.email_account.id;


--
-- TOC entry 226 (class 1259 OID 39087)
-- Name: image; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.image (
    id integer NOT NULL,
    mime_type character varying(255),
    photo_small bytea NOT NULL,
    photo_tiny bytea NOT NULL
);


--
-- TOC entry 225 (class 1259 OID 39086)
-- Name: image_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.image_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3474 (class 0 OID 0)
-- Dependencies: 225
-- Name: image_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.image_id_seq OWNED BY librosparroquiales.image.id;


--
-- TOC entry 228 (class 1259 OID 39096)
-- Name: mobile_number; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.mobile_number (
    id integer NOT NULL,
    person_id integer NOT NULL,
    mobile_number character varying(255)
);


--
-- TOC entry 227 (class 1259 OID 39095)
-- Name: mobile_number_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.mobile_number_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3475 (class 0 OID 0)
-- Dependencies: 227
-- Name: mobile_number_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.mobile_number_id_seq OWNED BY librosparroquiales.mobile_number.id;


--
-- TOC entry 230 (class 1259 OID 39103)
-- Name: parish; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.parish (
    address_id integer NOT NULL,
    id integer NOT NULL,
    name character varying(255),
    nif character varying(255),
    tfno character varying(255)
);


--
-- TOC entry 229 (class 1259 OID 39102)
-- Name: parish_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.parish_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3476 (class 0 OID 0)
-- Dependencies: 229
-- Name: parish_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.parish_id_seq OWNED BY librosparroquiales.parish.id;


--
-- TOC entry 232 (class 1259 OID 39112)
-- Name: parish_priest; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.parish_priest (
    active boolean,
    end_date date,
    id integer NOT NULL,
    init_date date,
    parish_id integer NOT NULL,
    person_data integer,
    nif character varying(255)
);


--
-- TOC entry 231 (class 1259 OID 39111)
-- Name: parish_priest_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.parish_priest_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3477 (class 0 OID 0)
-- Dependencies: 231
-- Name: parish_priest_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.parish_priest_id_seq OWNED BY librosparroquiales.parish_priest.id;


--
-- TOC entry 234 (class 1259 OID 39121)
-- Name: person; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.person (
    birthday date,
    gender character(1) NOT NULL,
    id integer NOT NULL,
    married boolean NOT NULL,
    person_type character varying(31) NOT NULL,
    name character varying(255),
    nickname character varying(255),
    surname1 character varying(255),
    surname2 character varying(255),
    CONSTRAINT person_gender_check CHECK ((gender = ANY (ARRAY['M'::bpchar, 'F'::bpchar, 'N'::bpchar])))
);


--
-- TOC entry 233 (class 1259 OID 39120)
-- Name: person_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.person_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3478 (class 0 OID 0)
-- Dependencies: 233
-- Name: person_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.person_id_seq OWNED BY librosparroquiales.person.id;


--
-- TOC entry 236 (class 1259 OID 39131)
-- Name: relative; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.relative (
    address_id integer,
    id integer NOT NULL,
    person_data integer,
    relative_type character varying(31) NOT NULL,
    birth_location character varying(255),
    nif character varying(255)
);


--
-- TOC entry 235 (class 1259 OID 39130)
-- Name: relative_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.relative_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3479 (class 0 OID 0)
-- Dependencies: 235
-- Name: relative_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.relative_id_seq OWNED BY librosparroquiales.relative.id;


--
-- TOC entry 238 (class 1259 OID 39142)
-- Name: social_user; Type: TABLE; Schema: librosparroquiales; Owner: -
--

CREATE TABLE librosparroquiales.social_user (
    email_verified boolean,
    id integer NOT NULL,
    person_id integer NOT NULL,
    email character varying(255),
    image_url character varying(255),
    iss character varying(255),
    name character varying(255),
    provider character varying(255),
    provider_id character varying(255),
    upn character varying(255),
    user_id character varying(255)
);


--
-- TOC entry 237 (class 1259 OID 39141)
-- Name: social_user_id_seq; Type: SEQUENCE; Schema: librosparroquiales; Owner: -
--

CREATE SEQUENCE librosparroquiales.social_user_id_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


--
-- TOC entry 3480 (class 0 OID 0)
-- Dependencies: 237
-- Name: social_user_id_seq; Type: SEQUENCE OWNED BY; Schema: librosparroquiales; Owner: -
--

ALTER SEQUENCE librosparroquiales.social_user_id_seq OWNED BY librosparroquiales.social_user.id;


--
-- TOC entry 3232 (class 2604 OID 39047)
-- Name: address id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.address ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.address_id_seq'::regclass);


--
-- TOC entry 3234 (class 2604 OID 39065)
-- Name: baptism_authorization id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_authorization ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.baptism_authorization_id_seq'::regclass);


--
-- TOC entry 3235 (class 2604 OID 39074)
-- Name: baptism_request id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.baptism_request_id_seq'::regclass);


--
-- TOC entry 3233 (class 2604 OID 39056)
-- Name: baptismal_candidate id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptismal_candidate ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.baptismal_candidate_id_seq'::regclass);


--
-- TOC entry 3237 (class 2604 OID 39083)
-- Name: email_account id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.email_account ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.email_account_id_seq'::regclass);


--
-- TOC entry 3238 (class 2604 OID 39090)
-- Name: image id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.image ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.image_id_seq'::regclass);


--
-- TOC entry 3239 (class 2604 OID 39099)
-- Name: mobile_number id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.mobile_number ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.mobile_number_id_seq'::regclass);


--
-- TOC entry 3240 (class 2604 OID 39106)
-- Name: parish id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.parish_id_seq'::regclass);


--
-- TOC entry 3241 (class 2604 OID 39115)
-- Name: parish_priest id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish_priest ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.parish_priest_id_seq'::regclass);


--
-- TOC entry 3242 (class 2604 OID 39124)
-- Name: person id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.person ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.person_id_seq'::regclass);


--
-- TOC entry 3243 (class 2604 OID 39134)
-- Name: relative id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.relative ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.relative_id_seq'::regclass);


--
-- TOC entry 3244 (class 2604 OID 39145)
-- Name: social_user id; Type: DEFAULT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.social_user ALTER COLUMN id SET DEFAULT nextval('librosparroquiales.social_user_id_seq'::regclass);




--
-- TOC entry 3481 (class 0 OID 0)
-- Dependencies: 215
-- Name: address_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.address_id_seq', 17, true);


--
-- TOC entry 3482 (class 0 OID 0)
-- Dependencies: 219
-- Name: baptism_authorization_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.baptism_authorization_id_seq', 1, false);


--
-- TOC entry 3483 (class 0 OID 0)
-- Dependencies: 221
-- Name: baptism_request_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.baptism_request_id_seq', 5, true);


--
-- TOC entry 3484 (class 0 OID 0)
-- Dependencies: 217
-- Name: baptismal_candidate_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.baptismal_candidate_id_seq', 13, true);


--
-- TOC entry 3485 (class 0 OID 0)
-- Dependencies: 223
-- Name: email_account_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.email_account_id_seq', 18, true);


--
-- TOC entry 3486 (class 0 OID 0)
-- Dependencies: 225
-- Name: image_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.image_id_seq', 1, false);


--
-- TOC entry 3487 (class 0 OID 0)
-- Dependencies: 227
-- Name: mobile_number_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.mobile_number_id_seq', 19, true);


--
-- TOC entry 3488 (class 0 OID 0)
-- Dependencies: 229
-- Name: parish_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.parish_id_seq', 1, true);


--
-- TOC entry 3489 (class 0 OID 0)
-- Dependencies: 231
-- Name: parish_priest_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.parish_priest_id_seq', 1, true);


--
-- TOC entry 3490 (class 0 OID 0)
-- Dependencies: 233
-- Name: person_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.person_id_seq', 33, true);


--
-- TOC entry 3491 (class 0 OID 0)
-- Dependencies: 235
-- Name: relative_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.relative_id_seq', 16, true);


--
-- TOC entry 3492 (class 0 OID 0)
-- Dependencies: 237
-- Name: social_user_id_seq; Type: SEQUENCE SET; Schema: librosparroquiales; Owner: -
--

SELECT pg_catalog.setval('librosparroquiales.social_user_id_seq', 1, false);


--
-- TOC entry 3247 (class 2606 OID 39051)
-- Name: address address_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.address
    ADD CONSTRAINT address_pkey PRIMARY KEY (id);


--
-- TOC entry 3253 (class 2606 OID 39069)
-- Name: baptism_authorization baptism_authorization_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_authorization
    ADD CONSTRAINT baptism_authorization_pkey PRIMARY KEY (id);


--
-- TOC entry 3255 (class 2606 OID 39078)
-- Name: baptism_request baptism_request_candidate_key; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT baptism_request_candidate_key UNIQUE (candidate);


--
-- TOC entry 3257 (class 2606 OID 39076)
-- Name: baptism_request baptism_request_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT baptism_request_pkey PRIMARY KEY (id);


--
-- TOC entry 3249 (class 2606 OID 39060)
-- Name: baptismal_candidate baptismal_candidate_person_data_key; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptismal_candidate
    ADD CONSTRAINT baptismal_candidate_person_data_key UNIQUE (person_data);


--
-- TOC entry 3251 (class 2606 OID 39058)
-- Name: baptismal_candidate baptismal_candidate_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptismal_candidate
    ADD CONSTRAINT baptismal_candidate_pkey PRIMARY KEY (id);


--
-- TOC entry 3259 (class 2606 OID 39085)
-- Name: email_account email_account_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.email_account
    ADD CONSTRAINT email_account_pkey PRIMARY KEY (id);


--
-- TOC entry 3261 (class 2606 OID 39094)
-- Name: image image_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.image
    ADD CONSTRAINT image_pkey PRIMARY KEY (id);


--
-- TOC entry 3263 (class 2606 OID 39101)
-- Name: mobile_number mobile_number_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.mobile_number
    ADD CONSTRAINT mobile_number_pkey PRIMARY KEY (id);


--
-- TOC entry 3265 (class 2606 OID 39110)
-- Name: parish parish_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish
    ADD CONSTRAINT parish_pkey PRIMARY KEY (id);


--
-- TOC entry 3267 (class 2606 OID 39119)
-- Name: parish_priest parish_priest_person_data_key; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish_priest
    ADD CONSTRAINT parish_priest_person_data_key UNIQUE (person_data);


--
-- TOC entry 3269 (class 2606 OID 39117)
-- Name: parish_priest parish_priest_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish_priest
    ADD CONSTRAINT parish_priest_pkey PRIMARY KEY (id);


--
-- TOC entry 3271 (class 2606 OID 39129)
-- Name: person person_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.person
    ADD CONSTRAINT person_pkey PRIMARY KEY (id);


--
-- TOC entry 3273 (class 2606 OID 39140)
-- Name: relative relative_person_data_key; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.relative
    ADD CONSTRAINT relative_person_data_key UNIQUE (person_data);


--
-- TOC entry 3275 (class 2606 OID 39138)
-- Name: relative relative_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.relative
    ADD CONSTRAINT relative_pkey PRIMARY KEY (id);


--
-- TOC entry 3277 (class 2606 OID 39149)
-- Name: social_user social_user_pkey; Type: CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.social_user
    ADD CONSTRAINT social_user_pkey PRIMARY KEY (id);


--
-- TOC entry 3278 (class 2606 OID 39150)
-- Name: baptismal_candidate fk4x2ld88m9amq0fvta3v5g9y12; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptismal_candidate
    ADD CONSTRAINT fk4x2ld88m9amq0fvta3v5g9y12 FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id);


--
-- TOC entry 3295 (class 2606 OID 39230)
-- Name: relative fk687xbifus0h72glfo87i1sf0u; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.relative
    ADD CONSTRAINT fk687xbifus0h72glfo87i1sf0u FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id);


--
-- TOC entry 3280 (class 2606 OID 39195)
-- Name: baptism_request fk6fsmyhqni07r3sjcw6lxn4uvr; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fk6fsmyhqni07r3sjcw6lxn4uvr FOREIGN KEY (mother_grandfather_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3281 (class 2606 OID 39170)
-- Name: baptism_request fk6x5e7p6wljdj6spklbmyfnwre; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fk6x5e7p6wljdj6spklbmyfnwre FOREIGN KEY (father_grandfather_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3292 (class 2606 OID 39215)
-- Name: parish fk9174k5hgsiilr4o9jsli5whog; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish
    ADD CONSTRAINT fk9174k5hgsiilr4o9jsli5whog FOREIGN KEY (address_id) REFERENCES librosparroquiales.address(id);


--
-- TOC entry 3282 (class 2606 OID 39185)
-- Name: baptism_request fk9720lnkphro7caofavlo3b2fb; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fk9720lnkphro7caofavlo3b2fb FOREIGN KEY (godmother_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3283 (class 2606 OID 39190)
-- Name: baptism_request fkdjkifi7pgaa8erydmf3ed2six; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkdjkifi7pgaa8erydmf3ed2six FOREIGN KEY (mother_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3297 (class 2606 OID 39240)
-- Name: social_user fkedwltg04qikracvkgoqnxailn; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.social_user
    ADD CONSTRAINT fkedwltg04qikracvkgoqnxailn FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3290 (class 2606 OID 39205)
-- Name: email_account fkgghgflgpm40klea9owddachtr; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.email_account
    ADD CONSTRAINT fkgghgflgpm40klea9owddachtr FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3293 (class 2606 OID 39220)
-- Name: parish_priest fkhecshgd9qbcyhta09vgc6ccp; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish_priest
    ADD CONSTRAINT fkhecshgd9qbcyhta09vgc6ccp FOREIGN KEY (parish_id) REFERENCES librosparroquiales.parish(id);


--
-- TOC entry 3284 (class 2606 OID 39160)
-- Name: baptism_request fkhrb20p1oofrvjx6vbvo4053ni; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkhrb20p1oofrvjx6vbvo4053ni FOREIGN KEY (candidate) REFERENCES librosparroquiales.baptismal_candidate(id);


--
-- TOC entry 3285 (class 2606 OID 39175)
-- Name: baptism_request fkhwdxpcick09lf12ybvbuf1m5d; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkhwdxpcick09lf12ybvbuf1m5d FOREIGN KEY (father_grandmother_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3296 (class 2606 OID 39235)
-- Name: relative fkiexwlm8g0tyvpqabjojlnl94p; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.relative
    ADD CONSTRAINT fkiexwlm8g0tyvpqabjojlnl94p FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3286 (class 2606 OID 39200)
-- Name: baptism_request fkirv9qvhc3801qehq9jbereyoy; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkirv9qvhc3801qehq9jbereyoy FOREIGN KEY (mother_grandmother_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3287 (class 2606 OID 39180)
-- Name: baptism_request fkjcyob6c1orh22rxo5w55c84m8; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkjcyob6c1orh22rxo5w55c84m8 FOREIGN KEY (godfather_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3288 (class 2606 OID 47233)
-- Name: baptism_request fkku0oisxmgycuwn143lvtinp1x; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fkku0oisxmgycuwn143lvtinp1x FOREIGN KEY (minister_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3291 (class 2606 OID 39210)
-- Name: mobile_number fkle22sm5xuim6vc2xv6smb0rd4; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.mobile_number
    ADD CONSTRAINT fkle22sm5xuim6vc2xv6smb0rd4 FOREIGN KEY (person_id) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3279 (class 2606 OID 39155)
-- Name: baptismal_candidate fkm7sxtcqmieuenqftjwjb0go7s; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptismal_candidate
    ADD CONSTRAINT fkm7sxtcqmieuenqftjwjb0go7s FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id);


--
-- TOC entry 3289 (class 2606 OID 39165)
-- Name: baptism_request fknrkc3ld77y9eln8i774g5ut6h; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.baptism_request
    ADD CONSTRAINT fknrkc3ld77y9eln8i774g5ut6h FOREIGN KEY (father_id) REFERENCES librosparroquiales.relative(id);


--
-- TOC entry 3294 (class 2606 OID 39225)
-- Name: parish_priest fkr4twsr5pjs8umi8i7lyx1pa86; Type: FK CONSTRAINT; Schema: librosparroquiales; Owner: -
--

ALTER TABLE ONLY librosparroquiales.parish_priest
    ADD CONSTRAINT fkr4twsr5pjs8umi8i7lyx1pa86 FOREIGN KEY (person_data) REFERENCES librosparroquiales.person(id);


-- Completed on 2026-12-01 07:58:45 CET

--
-- PostgreSQL database dump complete
--

\unrestrict XrK1fv5Pb2zmEiqlap4RlEv84COy1WdiRK6CxFquLkDMe1cGKLsGFsf4r0L9P1X

