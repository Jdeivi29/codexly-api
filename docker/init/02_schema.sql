--
-- PostgreSQL database dump
--


-- Dumped from database version 17.8 (Debian 17.8-1.pgdg12+1)
-- Dumped by pg_dump version 17.8 (Debian 17.8-1.pgdg12+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: codexly; Type: SCHEMA; Schema: -; Owner: -
--

CREATE SCHEMA codexly;


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: ac_accounts; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_accounts (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    code character varying(20) NOT NULL,
    name character varying(100) NOT NULL,
    type character varying(15) NOT NULL,
    parent_id uuid,
    level integer DEFAULT 1 NOT NULL,
    is_postable boolean DEFAULT true NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ac_cost_centers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_cost_centers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ac_expenses; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_expenses (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    fiscal_period_id uuid,
    provider_name character varying(150) NOT NULL,
    description character varying(200) NOT NULL,
    type character varying(50) NOT NULL,
    total_payment numeric(19,2) NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    paid_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ac_fiscal_periods; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_fiscal_periods (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    initial_date timestamp with time zone NOT NULL,
    final_date timestamp with time zone NOT NULL,
    status character varying(20) DEFAULT 'OPEN'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ac_journal_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_journal_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    journal_id uuid NOT NULL,
    account_id uuid NOT NULL,
    cost_center_id uuid,
    debit_amount numeric(19,2) DEFAULT 0 NOT NULL,
    credit_amount numeric(19,2) DEFAULT 0 NOT NULL,
    description character varying(200),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ac_journals; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_journals (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    fiscal_period_id uuid,
    reference_id uuid NOT NULL,
    reference_type character varying(30) NOT NULL,
    type character varying(20) NOT NULL,
    description character varying(200) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    reversed_by_id uuid,
    is_reversed boolean DEFAULT false NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ac_tax_rules; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ac_tax_rules (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    rate numeric(5,2) NOT NULL,
    type character varying(20) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: bi_credit_notes; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.bi_credit_notes (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    invoice_id uuid NOT NULL,
    note_number character varying(50) NOT NULL,
    reason character varying(200),
    amount numeric(19,2) NOT NULL,
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    cufe character varying(200),
    xml_content text,
    issued_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: bi_dian_responses; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.bi_dian_responses (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    reference_id uuid NOT NULL,
    reference_type character varying(20) NOT NULL,
    status_code character varying(20) NOT NULL,
    message text,
    raw_response text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: bi_invoice_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.bi_invoice_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    invoice_id uuid NOT NULL,
    description character varying(200) NOT NULL,
    quantity numeric(10,3) NOT NULL,
    unit_price numeric(19,2) NOT NULL,
    tax_rate numeric(5,2) DEFAULT 0 NOT NULL,
    subtotal numeric(19,2) NOT NULL,
    tax_amount numeric(19,2) DEFAULT 0 NOT NULL,
    total numeric(19,2) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: bi_invoices; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.bi_invoices (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    resolution_id uuid,
    invoice_number character varying(50) NOT NULL,
    cufe character varying(200),
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    subtotal numeric(19,2) DEFAULT 0 NOT NULL,
    tax numeric(19,2) DEFAULT 0 NOT NULL,
    total numeric(19,2) DEFAULT 0 NOT NULL,
    xml_content text,
    pdf_url character varying(500),
    issued_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    paid_amount numeric(19,2) DEFAULT 0 NOT NULL,
    balance_due numeric(19,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: bi_resolutions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.bi_resolutions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    number character varying(50) NOT NULL,
    prefix character varying(10),
    from_number bigint NOT NULL,
    to_number bigint NOT NULL,
    current_number bigint NOT NULL,
    valid_from date NOT NULL,
    valid_until date NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_brands; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_brands (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    logo_url character varying(500),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_categories; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_categories (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_product_descriptions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_product_descriptions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    title character varying(200) NOT NULL,
    body text NOT NULL,
    sort_order smallint DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ca_product_spec_options; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_product_spec_options (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    spec_option_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ca_product_spec_types; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_product_spec_types (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    spec_type_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ca_products; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_products (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(150) NOT NULL,
    slug character varying(200) NOT NULL,
    description text,
    subcategory_id uuid NOT NULL,
    brand_id uuid,
    supplier_id uuid NOT NULL,
    sale_price bigint NOT NULL,
    discount_price bigint,
    has_discount boolean DEFAULT false NOT NULL,
    discount_percentage numeric(5,2),
    has_warranty boolean DEFAULT false NOT NULL,
    warranty_months smallint,
    is_serialized boolean DEFAULT false NOT NULL,
    tags character varying(50)[] DEFAULT '{}'::character varying[] NOT NULL,
    commission numeric(5,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_reviews; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_reviews (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    customer_id uuid,
    author_name character varying(100) NOT NULL,
    rating smallint NOT NULL,
    title character varying(200),
    body text,
    helpful integer DEFAULT 0 NOT NULL,
    not_helpful integer DEFAULT 0 NOT NULL,
    is_verified boolean DEFAULT false NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid,
    CONSTRAINT ca_reviews_rating_check CHECK (((rating >= 1) AND (rating <= 5)))
);


--
-- Name: ca_spec_options; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_spec_options (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    spec_type_id uuid NOT NULL,
    value character varying(100) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_spec_types; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_spec_types (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    unit character varying(30),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_subcategories; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_subcategories (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    category_id uuid NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_suppliers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_suppliers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(150) NOT NULL,
    contact character varying(150),
    email character varying(150),
    phone character varying(20),
    address character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_variant_images; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_variant_images (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    variant_id uuid NOT NULL,
    url character varying(500) NOT NULL,
    sort_order smallint DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ca_variant_spec_options; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_variant_spec_options (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    variant_id uuid NOT NULL,
    spec_option_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ca_variants; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ca_variants (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    sku character varying(50) NOT NULL,
    barcode character varying(50),
    name character varying(150) NOT NULL,
    sale_price bigint NOT NULL,
    cost_price bigint DEFAULT 0 NOT NULL,
    weight numeric(10,3),
    height numeric(10,3),
    width numeric(10,3),
    length numeric(10,3),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: co_commission_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.co_commission_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    commission_id uuid NOT NULL,
    order_item_id uuid NOT NULL,
    amount bigint NOT NULL,
    is_deduction boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: co_commission_rules; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.co_commission_rules (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    seller_id uuid,
    variant_id uuid,
    category_id uuid,
    rate numeric(5,2) NOT NULL,
    priority integer DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: co_commissions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.co_commissions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    seller_id uuid NOT NULL,
    fiscal_period_id uuid NOT NULL,
    initial_period date NOT NULL,
    final_period date NOT NULL,
    gross_amount bigint DEFAULT 0 NOT NULL,
    deductions bigint DEFAULT 0 NOT NULL,
    total_payment bigint DEFAULT 0 NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    reversed_by_id uuid,
    is_reversed boolean DEFAULT false NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: cr_addresses; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_addresses (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    label character varying(50) NOT NULL,
    address character varying(200) NOT NULL,
    city character varying(100),
    province character varying(100),
    country character varying(100) DEFAULT 'Colombia'::character varying NOT NULL,
    postal_code character varying(20),
    is_default boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: cr_customer_notes; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_customer_notes (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    body text NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: cr_customers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_customers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid,
    segment character varying(50),
    notes text,
    total_orders integer DEFAULT 0 NOT NULL,
    total_spent bigint DEFAULT 0 NOT NULL,
    last_order_at timestamp with time zone,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid,
    first_name character varying(50) DEFAULT ''::character varying NOT NULL,
    last_name character varying(50) DEFAULT ''::character varying NOT NULL,
    email character varying(150),
    phone character varying(20),
    document_type character varying(20),
    document_number character varying(30),
    credit_limit bigint DEFAULT 0 NOT NULL,
    credit_used bigint DEFAULT 0 NOT NULL
);


--
-- Name: cr_leads; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_leads (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(150) NOT NULL,
    email character varying(150),
    phone character varying(20),
    source character varying(50),
    status character varying(20) DEFAULT 'NEW'::character varying NOT NULL,
    notes text,
    assigned_to uuid,
    converted_at timestamp with time zone,
    customer_id uuid,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: cr_ticket_messages; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_ticket_messages (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    ticket_id uuid NOT NULL,
    author_id uuid NOT NULL,
    body text NOT NULL,
    is_internal boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: cr_tickets; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.cr_tickets (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    subject character varying(200) NOT NULL,
    status character varying(20) DEFAULT 'OPEN'::character varying NOT NULL,
    priority character varying(20) DEFAULT 'NORMAL'::character varying NOT NULL,
    assigned_to uuid,
    resolved_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ia_api_keys; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_api_keys (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    name character varying(100) NOT NULL,
    key_hash character varying(100) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    expires_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ia_audit_logs; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_audit_logs (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid,
    action character varying(50) NOT NULL,
    entity character varying(100) NOT NULL,
    entity_id uuid,
    old_value text,
    new_value text,
    ip_address character varying(45),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: ia_groups; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_groups (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ia_modules; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_modules (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ia_options; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_options (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    module_id uuid NOT NULL,
    name character varying(100) NOT NULL,
    path character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ia_otp; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_otp (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    code character varying(10) NOT NULL,
    type character varying(30) NOT NULL,
    used boolean DEFAULT false NOT NULL,
    expires_at timestamp with time zone NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: ia_permissions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_permissions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    role_id uuid NOT NULL,
    path character varying(200) NOT NULL,
    method character varying(10) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ia_role_modules; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_role_modules (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    role_id uuid NOT NULL,
    module_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ia_role_options; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_role_options (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    role_id uuid NOT NULL,
    option_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ia_roles; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_roles (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(50) NOT NULL,
    description character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: ia_sessions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_sessions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    refresh_token text NOT NULL,
    ip_address character varying(45),
    user_agent text,
    expires_at timestamp with time zone NOT NULL,
    revoked boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: ia_staff; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_staff (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    first_name character varying(50) NOT NULL,
    last_name character varying(50) NOT NULL,
    email character varying(150),
    phone character varying(20),
    document_type character varying(20),
    document_number character varying(30),
    address character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: ia_user_roles; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_user_roles (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    role_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: ia_users; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.ia_users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    staff_id uuid NOT NULL,
    username character varying(150) NOT NULL,
    password character varying(60) NOT NULL,
    status character varying(20) DEFAULT 'INACTIVE'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_adjustment_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_adjustment_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    adjustment_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    quantity bigint NOT NULL,
    type character varying(10) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: in_adjustments; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_adjustments (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    warehouse_id uuid NOT NULL,
    reason character varying(200) NOT NULL,
    notes text,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    approved_by uuid,
    approved_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_item_movements; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_item_movements (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    item_id uuid NOT NULL,
    type character varying(30) NOT NULL,
    reference_id uuid,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: in_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    serial_number character varying(100) NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    purchase_price bigint DEFAULT 0 NOT NULL,
    status character varying(20) DEFAULT 'AVAILABLE'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_serial_numbers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_serial_numbers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    serial_number character varying(100) NOT NULL,
    status character varying(20) DEFAULT 'IN_STOCK'::character varying NOT NULL,
    order_item_id uuid,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_stock; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_stock (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    available_quantity bigint DEFAULT 0 NOT NULL,
    reserved_quantity bigint DEFAULT 0 NOT NULL,
    incoming_quantity bigint DEFAULT 0 NOT NULL,
    damaged_quantity bigint DEFAULT 0 NOT NULL,
    returned_quantity bigint DEFAULT 0 NOT NULL,
    purchase_price bigint DEFAULT 0 NOT NULL,
    status character varying(20) DEFAULT 'AVAILABLE'::character varying NOT NULL,
    version bigint DEFAULT 0 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    min_stock bigint DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_stock_movements; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_stock_movements (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    stock_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    type character varying(30) NOT NULL,
    quantity bigint NOT NULL,
    reference_id uuid,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: in_transfer_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_transfer_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    transfer_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    quantity bigint NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: in_transfers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_transfers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    from_warehouse_id uuid NOT NULL,
    to_warehouse_id uuid NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: in_warehouses; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.in_warehouses (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    description character varying(200),
    address character varying(200),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: lo_couriers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.lo_couriers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    contact character varying(150),
    phone character varying(20),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: lo_fulfillment_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.lo_fulfillment_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    fulfillment_order_id uuid NOT NULL,
    order_item_id uuid NOT NULL,
    quantity_requested numeric(10,3) NOT NULL,
    quantity_picked numeric(10,3) DEFAULT 0 NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: lo_fulfillment_orders; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.lo_fulfillment_orders (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    assigned_to uuid,
    started_at timestamp with time zone,
    completed_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: lo_shipment_tracking; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.lo_shipment_tracking (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    shipment_id uuid NOT NULL,
    status character varying(20) NOT NULL,
    description character varying(300),
    location character varying(200),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: lo_shipments; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.lo_shipments (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    courier_id uuid,
    tracking_number character varying(100),
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    address character varying(200),
    city character varying(100),
    estimated_at date,
    delivered_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: no_notifications; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.no_notifications (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    user_id uuid NOT NULL,
    type character varying(100) NOT NULL,
    title character varying(200) NOT NULL,
    body text NOT NULL,
    reference_id uuid,
    reference_type character varying(50),
    read boolean DEFAULT false NOT NULL,
    read_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: no_templates; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.no_templates (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    subject character varying(200),
    body text NOT NULL,
    channel character varying(20) NOT NULL,
    type character varying(100) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: pa_payment_methods; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pa_payment_methods (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    type character varying(20) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: pa_refunds; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pa_refunds (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    transaction_id uuid NOT NULL,
    order_id uuid NOT NULL,
    amount numeric(19,2) NOT NULL,
    reason character varying(200),
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: pa_transactions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pa_transactions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    payment_method_id uuid,
    transaction_number character varying(50) NOT NULL,
    type character varying(20) DEFAULT 'PAYMENT'::character varying NOT NULL,
    amount numeric(19,2) NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: pa_webhooks; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pa_webhooks (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    provider character varying(50) NOT NULL,
    event_type character varying(100) NOT NULL,
    payload text NOT NULL,
    status character varying(20) DEFAULT 'RECEIVED'::character varying NOT NULL,
    processed_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: pu_goods_receipt_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_goods_receipt_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    goods_receipt_id uuid NOT NULL,
    purchase_item_id uuid NOT NULL,
    received_quantity numeric(10,3) NOT NULL,
    serial_numbers text[],
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: pu_goods_receipts; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_goods_receipts (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    purchase_order_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    notes text,
    received_at timestamp with time zone DEFAULT now() NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: pu_purchase_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_purchase_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    purchase_order_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    quantity numeric(10,3) NOT NULL,
    received_quantity numeric(10,3) DEFAULT 0 NOT NULL,
    unit_price numeric(19,2) NOT NULL,
    unit_discount numeric(19,2) DEFAULT 0 NOT NULL,
    is_serialized boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: pu_purchase_orders; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_purchase_orders (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    supplier_id uuid NOT NULL,
    external_invoice character varying(50),
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    subtotal numeric(19,2) DEFAULT 0 NOT NULL,
    discount numeric(19,2) DEFAULT 0 NOT NULL,
    tax numeric(19,2) DEFAULT 0 NOT NULL,
    total numeric(19,2) DEFAULT 0 NOT NULL,
    notes text,
    expected_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: pu_supplier_invoices; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_supplier_invoices (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    purchase_order_id uuid NOT NULL,
    invoice_number character varying(50) NOT NULL,
    amount numeric(19,2) NOT NULL,
    due_date date,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: pu_supplier_return_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_supplier_return_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    supplier_return_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    quantity numeric(10,3) NOT NULL,
    unit_price numeric(19,2) DEFAULT 0 NOT NULL,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: pu_supplier_returns; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.pu_supplier_returns (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    purchase_order_id uuid NOT NULL,
    supplier_id uuid NOT NULL,
    warehouse_id uuid NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    reason text,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: re_return_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.re_return_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    return_id uuid NOT NULL,
    order_item_id uuid NOT NULL,
    replacement_order_item_id uuid,
    quantity numeric(10,3) NOT NULL,
    refund_type character varying(20) NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    detail character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    disposition character varying(20),
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: re_returns; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.re_returns (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    type character varying(20) DEFAULT 'RETURN'::character varying NOT NULL,
    status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: re_warranties; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.re_warranties (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    product_id uuid NOT NULL,
    customer_id uuid NOT NULL,
    order_id uuid NOT NULL,
    serial_number character varying(100),
    starts_at date NOT NULL,
    expires_at date NOT NULL,
    status character varying(20) DEFAULT 'ACTIVE'::character varying NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: re_warranty_claims; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.re_warranty_claims (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    warranty_id uuid NOT NULL,
    return_id uuid,
    description text,
    status character varying(20) DEFAULT 'OPEN'::character varying NOT NULL,
    resolved_at timestamp with time zone,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: rp_kpi_metrics; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.rp_kpi_metrics (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    value numeric(19,4) NOT NULL,
    unit character varying(30),
    period_from date NOT NULL,
    period_to date NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: rp_snapshots; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.rp_snapshots (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    type character varying(50) NOT NULL,
    period_from date NOT NULL,
    period_to date NOT NULL,
    data jsonb DEFAULT '{}'::jsonb NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: sa_cart_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_cart_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    cart_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    quantity integer DEFAULT 1 NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sa_carts; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_carts (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sa_coupon_redemptions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_coupon_redemptions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    coupon_id uuid NOT NULL,
    order_id uuid NOT NULL,
    customer_id uuid NOT NULL,
    discount numeric(19,2) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sa_coupons; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_coupons (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    code character varying(50) NOT NULL,
    description character varying(200),
    type character varying(20) NOT NULL,
    value numeric(10,2) NOT NULL,
    min_order_amount bigint,
    max_uses integer,
    used_count integer DEFAULT 0 NOT NULL,
    valid_from timestamp with time zone,
    valid_until timestamp with time zone,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: sa_order_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_order_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid,
    serial_number character varying(100),
    quantity numeric(10,3) NOT NULL,
    purchase_price numeric(19,2) DEFAULT 0 NOT NULL,
    sale_price numeric(19,2) NOT NULL,
    discount_percentage numeric(5,2) DEFAULT 0 NOT NULL,
    commission numeric(5,2) DEFAULT 0 NOT NULL,
    is_serialized boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    backorder_quantity numeric(19,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: sa_order_movements; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_order_movements (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    order_id uuid NOT NULL,
    from_status character varying(20),
    to_status character varying(20) NOT NULL,
    type character varying(30) NOT NULL,
    notes character varying(300),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: sa_orders; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_orders (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    seller_id uuid,
    coupon_id uuid,
    source character varying(20) DEFAULT 'MANUAL'::character varying NOT NULL,
    status character varying(20) DEFAULT 'CREATED'::character varying NOT NULL,
    payment_status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    shipment_status character varying(20) DEFAULT 'PENDING'::character varying NOT NULL,
    withdrawal_type character varying(20) DEFAULT 'DELIVERY'::character varying NOT NULL,
    subtotal numeric(19,2) DEFAULT 0 NOT NULL,
    discount numeric(19,2) DEFAULT 0 NOT NULL,
    tax numeric(19,2) DEFAULT 0 NOT NULL,
    total numeric(19,2) DEFAULT 0 NOT NULL,
    notes text,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: sa_quote_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_quote_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    quote_id uuid NOT NULL,
    variant_id uuid NOT NULL,
    warehouse_id uuid,
    quantity numeric(10,3) NOT NULL,
    sale_price numeric(19,2) NOT NULL,
    discount_percentage numeric(5,2) DEFAULT 0 NOT NULL,
    notes text,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: sa_quotes; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_quotes (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    seller_id uuid,
    coupon_id uuid,
    source character varying(20) DEFAULT 'APP'::character varying NOT NULL,
    status character varying(20) DEFAULT 'DRAFT'::character varying NOT NULL,
    withdrawal_type character varying(20) DEFAULT 'DELIVERY'::character varying NOT NULL,
    subtotal numeric(19,2) DEFAULT 0 NOT NULL,
    discount numeric(19,2) DEFAULT 0 NOT NULL,
    tax numeric(19,2) DEFAULT 0 NOT NULL,
    total numeric(19,2) DEFAULT 0 NOT NULL,
    notes text,
    valid_until timestamp with time zone,
    order_id uuid,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: sa_wishlist_items; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_wishlist_items (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    wishlist_id uuid NOT NULL,
    product_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sa_wishlists; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sa_wishlists (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    customer_id uuid NOT NULL,
    name character varying(100) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sy_countries; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sy_countries (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    code character varying(5) NOT NULL,
    name character varying(100) NOT NULL,
    phone_code character varying(10),
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid,
    updated_by uuid
);


--
-- Name: sy_currencies; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sy_currencies (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    code character varying(5) NOT NULL,
    name character varying(50) NOT NULL,
    symbol character varying(10) NOT NULL,
    is_default boolean DEFAULT false NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: sy_feature_flags; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sy_feature_flags (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    enabled boolean DEFAULT false NOT NULL,
    description character varying(200),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: sy_settings; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.sy_settings (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    key character varying(100) NOT NULL,
    value text NOT NULL,
    description character varying(200),
    is_public boolean DEFAULT false NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: te_bank_accounts; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_bank_accounts (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    bank_name character varying(100) NOT NULL,
    account_number character varying(50) NOT NULL,
    account_type character varying(20) NOT NULL,
    currency character varying(5) DEFAULT 'COP'::character varying NOT NULL,
    balance numeric(19,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: te_bank_transactions; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_bank_transactions (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    bank_account_id uuid NOT NULL,
    type character varying(20) NOT NULL,
    amount numeric(19,2) NOT NULL,
    description character varying(200),
    reference_id uuid,
    reference_type character varying(30),
    reconciled boolean DEFAULT false NOT NULL,
    reconciled_at timestamp with time zone,
    transaction_date date DEFAULT CURRENT_DATE NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL
);


--
-- Name: te_cash_closings; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_cash_closings (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    cash_register_id uuid NOT NULL,
    opening_balance numeric(19,2) NOT NULL,
    closing_balance numeric(19,2) NOT NULL,
    total_in numeric(19,2) DEFAULT 0 NOT NULL,
    total_out numeric(19,2) DEFAULT 0 NOT NULL,
    notes text,
    closed_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: te_cash_movements; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_cash_movements (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    cash_register_id uuid NOT NULL,
    type character varying(20) NOT NULL,
    amount numeric(19,2) NOT NULL,
    description character varying(200),
    reference_id uuid,
    reference_type character varying(30),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: te_cash_registers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_cash_registers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(100) NOT NULL,
    warehouse_id uuid,
    balance numeric(19,2) DEFAULT 0 NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    updated_by uuid NOT NULL
);


--
-- Name: te_treasury_transfers; Type: TABLE; Schema: codexly; Owner: -
--

CREATE TABLE codexly.te_treasury_transfers (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    from_account_id uuid,
    to_account_id uuid,
    from_register_id uuid,
    to_register_id uuid,
    amount numeric(19,2) NOT NULL,
    description character varying(200),
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    created_by uuid NOT NULL,
    status character varying(20) DEFAULT 'COMPLETED'::character varying NOT NULL,
    approved_by uuid,
    approved_at timestamp with time zone,
    is_active boolean DEFAULT true NOT NULL,
    updated_at timestamp with time zone DEFAULT now() NOT NULL,
    updated_by uuid
);


--
-- Name: ac_accounts ac_accounts_code_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_accounts
    ADD CONSTRAINT ac_accounts_code_key UNIQUE (code);


--
-- Name: ac_accounts ac_accounts_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_accounts
    ADD CONSTRAINT ac_accounts_name_key UNIQUE (name);


--
-- Name: ac_accounts ac_accounts_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_accounts
    ADD CONSTRAINT ac_accounts_pkey PRIMARY KEY (id);


--
-- Name: ac_cost_centers ac_cost_centers_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_cost_centers
    ADD CONSTRAINT ac_cost_centers_name_key UNIQUE (name);


--
-- Name: ac_cost_centers ac_cost_centers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_cost_centers
    ADD CONSTRAINT ac_cost_centers_pkey PRIMARY KEY (id);


--
-- Name: ac_expenses ac_expenses_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_expenses
    ADD CONSTRAINT ac_expenses_pkey PRIMARY KEY (id);


--
-- Name: ac_fiscal_periods ac_fiscal_periods_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_fiscal_periods
    ADD CONSTRAINT ac_fiscal_periods_pkey PRIMARY KEY (id);


--
-- Name: ac_journal_items ac_journal_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journal_items
    ADD CONSTRAINT ac_journal_items_pkey PRIMARY KEY (id);


--
-- Name: ac_journals ac_journals_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journals
    ADD CONSTRAINT ac_journals_pkey PRIMARY KEY (id);


--
-- Name: ac_tax_rules ac_tax_rules_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_tax_rules
    ADD CONSTRAINT ac_tax_rules_name_key UNIQUE (name);


--
-- Name: ac_tax_rules ac_tax_rules_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_tax_rules
    ADD CONSTRAINT ac_tax_rules_pkey PRIMARY KEY (id);


--
-- Name: bi_credit_notes bi_credit_notes_note_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_credit_notes
    ADD CONSTRAINT bi_credit_notes_note_number_key UNIQUE (note_number);


--
-- Name: bi_credit_notes bi_credit_notes_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_credit_notes
    ADD CONSTRAINT bi_credit_notes_pkey PRIMARY KEY (id);


--
-- Name: bi_dian_responses bi_dian_responses_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_dian_responses
    ADD CONSTRAINT bi_dian_responses_pkey PRIMARY KEY (id);


--
-- Name: bi_invoice_items bi_invoice_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoice_items
    ADD CONSTRAINT bi_invoice_items_pkey PRIMARY KEY (id);


--
-- Name: bi_invoices bi_invoices_invoice_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoices
    ADD CONSTRAINT bi_invoices_invoice_number_key UNIQUE (invoice_number);


--
-- Name: bi_invoices bi_invoices_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoices
    ADD CONSTRAINT bi_invoices_pkey PRIMARY KEY (id);


--
-- Name: bi_resolutions bi_resolutions_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_resolutions
    ADD CONSTRAINT bi_resolutions_number_key UNIQUE (number);


--
-- Name: bi_resolutions bi_resolutions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_resolutions
    ADD CONSTRAINT bi_resolutions_pkey PRIMARY KEY (id);


--
-- Name: ca_brands ca_brands_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_brands
    ADD CONSTRAINT ca_brands_name_key UNIQUE (name);


--
-- Name: ca_brands ca_brands_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_brands
    ADD CONSTRAINT ca_brands_pkey PRIMARY KEY (id);


--
-- Name: ca_categories ca_categories_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_categories
    ADD CONSTRAINT ca_categories_name_key UNIQUE (name);


--
-- Name: ca_categories ca_categories_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_categories
    ADD CONSTRAINT ca_categories_pkey PRIMARY KEY (id);


--
-- Name: ca_product_descriptions ca_product_descriptions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_descriptions
    ADD CONSTRAINT ca_product_descriptions_pkey PRIMARY KEY (id);


--
-- Name: ca_product_spec_options ca_product_spec_options_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_options
    ADD CONSTRAINT ca_product_spec_options_pkey PRIMARY KEY (id);


--
-- Name: ca_product_spec_options ca_product_spec_options_product_id_spec_option_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_options
    ADD CONSTRAINT ca_product_spec_options_product_id_spec_option_id_key UNIQUE (product_id, spec_option_id);


--
-- Name: ca_product_spec_types ca_product_spec_types_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_types
    ADD CONSTRAINT ca_product_spec_types_pkey PRIMARY KEY (id);


--
-- Name: ca_product_spec_types ca_product_spec_types_product_id_spec_type_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_types
    ADD CONSTRAINT ca_product_spec_types_product_id_spec_type_id_key UNIQUE (product_id, spec_type_id);


--
-- Name: ca_products ca_products_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_name_key UNIQUE (name);


--
-- Name: ca_products ca_products_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_pkey PRIMARY KEY (id);


--
-- Name: ca_products ca_products_slug_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_slug_key UNIQUE (slug);


--
-- Name: ca_reviews ca_reviews_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_reviews
    ADD CONSTRAINT ca_reviews_pkey PRIMARY KEY (id);


--
-- Name: ca_spec_options ca_spec_options_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_spec_options
    ADD CONSTRAINT ca_spec_options_pkey PRIMARY KEY (id);


--
-- Name: ca_spec_options ca_spec_options_spec_type_id_value_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_spec_options
    ADD CONSTRAINT ca_spec_options_spec_type_id_value_key UNIQUE (spec_type_id, value);


--
-- Name: ca_spec_types ca_spec_types_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_spec_types
    ADD CONSTRAINT ca_spec_types_name_key UNIQUE (name);


--
-- Name: ca_spec_types ca_spec_types_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_spec_types
    ADD CONSTRAINT ca_spec_types_pkey PRIMARY KEY (id);


--
-- Name: ca_subcategories ca_subcategories_category_id_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_subcategories
    ADD CONSTRAINT ca_subcategories_category_id_name_key UNIQUE (category_id, name);


--
-- Name: ca_subcategories ca_subcategories_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_subcategories
    ADD CONSTRAINT ca_subcategories_pkey PRIMARY KEY (id);


--
-- Name: ca_suppliers ca_suppliers_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_suppliers
    ADD CONSTRAINT ca_suppliers_name_key UNIQUE (name);


--
-- Name: ca_suppliers ca_suppliers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_suppliers
    ADD CONSTRAINT ca_suppliers_pkey PRIMARY KEY (id);


--
-- Name: ca_variant_images ca_variant_images_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_images
    ADD CONSTRAINT ca_variant_images_pkey PRIMARY KEY (id);


--
-- Name: ca_variant_spec_options ca_variant_spec_options_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_spec_options
    ADD CONSTRAINT ca_variant_spec_options_pkey PRIMARY KEY (id);


--
-- Name: ca_variant_spec_options ca_variant_spec_options_variant_id_spec_option_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_spec_options
    ADD CONSTRAINT ca_variant_spec_options_variant_id_spec_option_id_key UNIQUE (variant_id, spec_option_id);


--
-- Name: ca_variants ca_variants_barcode_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variants
    ADD CONSTRAINT ca_variants_barcode_key UNIQUE (barcode);


--
-- Name: ca_variants ca_variants_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variants
    ADD CONSTRAINT ca_variants_pkey PRIMARY KEY (id);


--
-- Name: ca_variants ca_variants_sku_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variants
    ADD CONSTRAINT ca_variants_sku_key UNIQUE (sku);


--
-- Name: co_commission_items co_commission_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commission_items
    ADD CONSTRAINT co_commission_items_pkey PRIMARY KEY (id);


--
-- Name: co_commission_rules co_commission_rules_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commission_rules
    ADD CONSTRAINT co_commission_rules_pkey PRIMARY KEY (id);


--
-- Name: co_commissions co_commissions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commissions
    ADD CONSTRAINT co_commissions_pkey PRIMARY KEY (id);


--
-- Name: cr_addresses cr_addresses_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_addresses
    ADD CONSTRAINT cr_addresses_pkey PRIMARY KEY (id);


--
-- Name: cr_customer_notes cr_customer_notes_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customer_notes
    ADD CONSTRAINT cr_customer_notes_pkey PRIMARY KEY (id);


--
-- Name: cr_customers cr_customers_document_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_document_number_key UNIQUE (document_number);


--
-- Name: cr_customers cr_customers_email_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_email_key UNIQUE (email);


--
-- Name: cr_customers cr_customers_phone_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_phone_key UNIQUE (phone);


--
-- Name: cr_customers cr_customers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_pkey PRIMARY KEY (id);


--
-- Name: cr_customers cr_customers_user_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_user_id_key UNIQUE (user_id);


--
-- Name: cr_leads cr_leads_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_leads
    ADD CONSTRAINT cr_leads_pkey PRIMARY KEY (id);


--
-- Name: cr_ticket_messages cr_ticket_messages_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_ticket_messages
    ADD CONSTRAINT cr_ticket_messages_pkey PRIMARY KEY (id);


--
-- Name: cr_tickets cr_tickets_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_tickets
    ADD CONSTRAINT cr_tickets_pkey PRIMARY KEY (id);


--
-- Name: ia_api_keys ia_api_keys_key_hash_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_api_keys
    ADD CONSTRAINT ia_api_keys_key_hash_key UNIQUE (key_hash);


--
-- Name: ia_api_keys ia_api_keys_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_api_keys
    ADD CONSTRAINT ia_api_keys_pkey PRIMARY KEY (id);


--
-- Name: ia_audit_logs ia_audit_logs_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_audit_logs
    ADD CONSTRAINT ia_audit_logs_pkey PRIMARY KEY (id);


--
-- Name: ia_groups ia_groups_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_groups
    ADD CONSTRAINT ia_groups_name_key UNIQUE (name);


--
-- Name: ia_groups ia_groups_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_groups
    ADD CONSTRAINT ia_groups_pkey PRIMARY KEY (id);


--
-- Name: ia_modules ia_modules_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_modules
    ADD CONSTRAINT ia_modules_name_key UNIQUE (name);


--
-- Name: ia_modules ia_modules_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_modules
    ADD CONSTRAINT ia_modules_pkey PRIMARY KEY (id);


--
-- Name: ia_options ia_options_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_options
    ADD CONSTRAINT ia_options_pkey PRIMARY KEY (id);


--
-- Name: ia_otp ia_otp_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_otp
    ADD CONSTRAINT ia_otp_pkey PRIMARY KEY (id);


--
-- Name: ia_staff ia_people_document_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_staff
    ADD CONSTRAINT ia_people_document_number_key UNIQUE (document_number);


--
-- Name: ia_staff ia_people_email_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_staff
    ADD CONSTRAINT ia_people_email_key UNIQUE (email);


--
-- Name: ia_staff ia_people_phone_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_staff
    ADD CONSTRAINT ia_people_phone_key UNIQUE (phone);


--
-- Name: ia_staff ia_people_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_staff
    ADD CONSTRAINT ia_people_pkey PRIMARY KEY (id);


--
-- Name: ia_permissions ia_permissions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_permissions
    ADD CONSTRAINT ia_permissions_pkey PRIMARY KEY (id);


--
-- Name: ia_role_modules ia_role_modules_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_modules
    ADD CONSTRAINT ia_role_modules_pkey PRIMARY KEY (id);


--
-- Name: ia_role_modules ia_role_modules_role_id_module_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_modules
    ADD CONSTRAINT ia_role_modules_role_id_module_id_key UNIQUE (role_id, module_id);


--
-- Name: ia_role_options ia_role_options_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_options
    ADD CONSTRAINT ia_role_options_pkey PRIMARY KEY (id);


--
-- Name: ia_role_options ia_role_options_role_id_option_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_options
    ADD CONSTRAINT ia_role_options_role_id_option_id_key UNIQUE (role_id, option_id);


--
-- Name: ia_roles ia_roles_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_roles
    ADD CONSTRAINT ia_roles_name_key UNIQUE (name);


--
-- Name: ia_roles ia_roles_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_roles
    ADD CONSTRAINT ia_roles_pkey PRIMARY KEY (id);


--
-- Name: ia_sessions ia_sessions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_sessions
    ADD CONSTRAINT ia_sessions_pkey PRIMARY KEY (id);


--
-- Name: ia_sessions ia_sessions_refresh_token_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_sessions
    ADD CONSTRAINT ia_sessions_refresh_token_key UNIQUE (refresh_token);


--
-- Name: ia_user_roles ia_user_roles_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_user_roles
    ADD CONSTRAINT ia_user_roles_pkey PRIMARY KEY (id);


--
-- Name: ia_user_roles ia_user_roles_user_id_role_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_user_roles
    ADD CONSTRAINT ia_user_roles_user_id_role_id_key UNIQUE (user_id, role_id);


--
-- Name: ia_users ia_users_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_users
    ADD CONSTRAINT ia_users_pkey PRIMARY KEY (id);


--
-- Name: ia_users ia_users_username_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_users
    ADD CONSTRAINT ia_users_username_key UNIQUE (username);


--
-- Name: in_adjustment_items in_adjustment_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_adjustment_items
    ADD CONSTRAINT in_adjustment_items_pkey PRIMARY KEY (id);


--
-- Name: in_adjustments in_adjustments_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_adjustments
    ADD CONSTRAINT in_adjustments_pkey PRIMARY KEY (id);


--
-- Name: in_item_movements in_item_movements_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_item_movements
    ADD CONSTRAINT in_item_movements_pkey PRIMARY KEY (id);


--
-- Name: in_items in_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_items
    ADD CONSTRAINT in_items_pkey PRIMARY KEY (id);


--
-- Name: in_items in_items_serial_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_items
    ADD CONSTRAINT in_items_serial_number_key UNIQUE (serial_number);


--
-- Name: in_serial_numbers in_serial_numbers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_serial_numbers
    ADD CONSTRAINT in_serial_numbers_pkey PRIMARY KEY (id);


--
-- Name: in_serial_numbers in_serial_numbers_variant_id_serial_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_serial_numbers
    ADD CONSTRAINT in_serial_numbers_variant_id_serial_number_key UNIQUE (variant_id, serial_number);


--
-- Name: in_stock_movements in_stock_movements_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock_movements
    ADD CONSTRAINT in_stock_movements_pkey PRIMARY KEY (id);


--
-- Name: in_stock in_stock_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock
    ADD CONSTRAINT in_stock_pkey PRIMARY KEY (id);


--
-- Name: in_stock in_stock_variant_id_warehouse_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock
    ADD CONSTRAINT in_stock_variant_id_warehouse_id_key UNIQUE (variant_id, warehouse_id);


--
-- Name: in_transfer_items in_transfer_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfer_items
    ADD CONSTRAINT in_transfer_items_pkey PRIMARY KEY (id);


--
-- Name: in_transfers in_transfers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfers
    ADD CONSTRAINT in_transfers_pkey PRIMARY KEY (id);


--
-- Name: in_warehouses in_warehouses_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_warehouses
    ADD CONSTRAINT in_warehouses_name_key UNIQUE (name);


--
-- Name: in_warehouses in_warehouses_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_warehouses
    ADD CONSTRAINT in_warehouses_pkey PRIMARY KEY (id);


--
-- Name: lo_couriers lo_couriers_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_couriers
    ADD CONSTRAINT lo_couriers_name_key UNIQUE (name);


--
-- Name: lo_couriers lo_couriers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_couriers
    ADD CONSTRAINT lo_couriers_pkey PRIMARY KEY (id);


--
-- Name: lo_fulfillment_items lo_fulfillment_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_items
    ADD CONSTRAINT lo_fulfillment_items_pkey PRIMARY KEY (id);


--
-- Name: lo_fulfillment_orders lo_fulfillment_orders_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_orders
    ADD CONSTRAINT lo_fulfillment_orders_pkey PRIMARY KEY (id);


--
-- Name: lo_shipment_tracking lo_shipment_tracking_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_shipment_tracking
    ADD CONSTRAINT lo_shipment_tracking_pkey PRIMARY KEY (id);


--
-- Name: lo_shipments lo_shipments_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_shipments
    ADD CONSTRAINT lo_shipments_pkey PRIMARY KEY (id);


--
-- Name: no_notifications no_notifications_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.no_notifications
    ADD CONSTRAINT no_notifications_pkey PRIMARY KEY (id);


--
-- Name: no_templates no_templates_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.no_templates
    ADD CONSTRAINT no_templates_name_key UNIQUE (name);


--
-- Name: no_templates no_templates_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.no_templates
    ADD CONSTRAINT no_templates_pkey PRIMARY KEY (id);


--
-- Name: no_templates no_templates_type_channel_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.no_templates
    ADD CONSTRAINT no_templates_type_channel_key UNIQUE (type, channel);


--
-- Name: pa_payment_methods pa_payment_methods_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_payment_methods
    ADD CONSTRAINT pa_payment_methods_name_key UNIQUE (name);


--
-- Name: pa_payment_methods pa_payment_methods_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_payment_methods
    ADD CONSTRAINT pa_payment_methods_pkey PRIMARY KEY (id);


--
-- Name: pa_refunds pa_refunds_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_refunds
    ADD CONSTRAINT pa_refunds_pkey PRIMARY KEY (id);


--
-- Name: pa_transactions pa_transactions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_transactions
    ADD CONSTRAINT pa_transactions_pkey PRIMARY KEY (id);


--
-- Name: pa_transactions pa_transactions_transaction_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_transactions
    ADD CONSTRAINT pa_transactions_transaction_number_key UNIQUE (transaction_number);


--
-- Name: pa_webhooks pa_webhooks_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_webhooks
    ADD CONSTRAINT pa_webhooks_pkey PRIMARY KEY (id);


--
-- Name: pu_goods_receipt_items pu_goods_receipt_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipt_items
    ADD CONSTRAINT pu_goods_receipt_items_pkey PRIMARY KEY (id);


--
-- Name: pu_goods_receipts pu_goods_receipts_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipts
    ADD CONSTRAINT pu_goods_receipts_pkey PRIMARY KEY (id);


--
-- Name: pu_purchase_items pu_purchase_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_purchase_items
    ADD CONSTRAINT pu_purchase_items_pkey PRIMARY KEY (id);


--
-- Name: pu_purchase_orders pu_purchase_orders_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_purchase_orders
    ADD CONSTRAINT pu_purchase_orders_pkey PRIMARY KEY (id);


--
-- Name: pu_supplier_invoices pu_supplier_invoices_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_invoices
    ADD CONSTRAINT pu_supplier_invoices_pkey PRIMARY KEY (id);


--
-- Name: pu_supplier_return_items pu_supplier_return_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_return_items
    ADD CONSTRAINT pu_supplier_return_items_pkey PRIMARY KEY (id);


--
-- Name: pu_supplier_returns pu_supplier_returns_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_returns
    ADD CONSTRAINT pu_supplier_returns_pkey PRIMARY KEY (id);


--
-- Name: re_return_items re_return_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_return_items
    ADD CONSTRAINT re_return_items_pkey PRIMARY KEY (id);


--
-- Name: re_returns re_returns_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_returns
    ADD CONSTRAINT re_returns_pkey PRIMARY KEY (id);


--
-- Name: re_warranties re_warranties_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranties
    ADD CONSTRAINT re_warranties_pkey PRIMARY KEY (id);


--
-- Name: re_warranty_claims re_warranty_claims_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranty_claims
    ADD CONSTRAINT re_warranty_claims_pkey PRIMARY KEY (id);


--
-- Name: rp_kpi_metrics rp_kpi_metrics_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.rp_kpi_metrics
    ADD CONSTRAINT rp_kpi_metrics_pkey PRIMARY KEY (id);


--
-- Name: rp_snapshots rp_snapshots_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.rp_snapshots
    ADD CONSTRAINT rp_snapshots_pkey PRIMARY KEY (id);


--
-- Name: sa_cart_items sa_cart_items_cart_id_variant_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_cart_items
    ADD CONSTRAINT sa_cart_items_cart_id_variant_id_key UNIQUE (cart_id, variant_id);


--
-- Name: sa_cart_items sa_cart_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_cart_items
    ADD CONSTRAINT sa_cart_items_pkey PRIMARY KEY (id);


--
-- Name: sa_carts sa_carts_customer_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_carts
    ADD CONSTRAINT sa_carts_customer_id_key UNIQUE (customer_id);


--
-- Name: sa_carts sa_carts_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_carts
    ADD CONSTRAINT sa_carts_pkey PRIMARY KEY (id);


--
-- Name: sa_coupon_redemptions sa_coupon_redemptions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupon_redemptions
    ADD CONSTRAINT sa_coupon_redemptions_pkey PRIMARY KEY (id);


--
-- Name: sa_coupons sa_coupons_code_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupons
    ADD CONSTRAINT sa_coupons_code_key UNIQUE (code);


--
-- Name: sa_coupons sa_coupons_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupons
    ADD CONSTRAINT sa_coupons_pkey PRIMARY KEY (id);


--
-- Name: sa_order_items sa_order_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_items
    ADD CONSTRAINT sa_order_items_pkey PRIMARY KEY (id);


--
-- Name: sa_order_movements sa_order_movements_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_movements
    ADD CONSTRAINT sa_order_movements_pkey PRIMARY KEY (id);


--
-- Name: sa_orders sa_orders_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_orders
    ADD CONSTRAINT sa_orders_pkey PRIMARY KEY (id);


--
-- Name: sa_quote_items sa_quote_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quote_items
    ADD CONSTRAINT sa_quote_items_pkey PRIMARY KEY (id);


--
-- Name: sa_quotes sa_quotes_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quotes
    ADD CONSTRAINT sa_quotes_pkey PRIMARY KEY (id);


--
-- Name: sa_wishlist_items sa_wishlist_items_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlist_items
    ADD CONSTRAINT sa_wishlist_items_pkey PRIMARY KEY (id);


--
-- Name: sa_wishlist_items sa_wishlist_items_wishlist_id_product_id_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlist_items
    ADD CONSTRAINT sa_wishlist_items_wishlist_id_product_id_key UNIQUE (wishlist_id, product_id);


--
-- Name: sa_wishlists sa_wishlists_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlists
    ADD CONSTRAINT sa_wishlists_pkey PRIMARY KEY (id);


--
-- Name: sy_countries sy_countries_code_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_countries
    ADD CONSTRAINT sy_countries_code_key UNIQUE (code);


--
-- Name: sy_countries sy_countries_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_countries
    ADD CONSTRAINT sy_countries_pkey PRIMARY KEY (id);


--
-- Name: sy_currencies sy_currencies_code_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_currencies
    ADD CONSTRAINT sy_currencies_code_key UNIQUE (code);


--
-- Name: sy_currencies sy_currencies_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_currencies
    ADD CONSTRAINT sy_currencies_pkey PRIMARY KEY (id);


--
-- Name: sy_feature_flags sy_feature_flags_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_feature_flags
    ADD CONSTRAINT sy_feature_flags_name_key UNIQUE (name);


--
-- Name: sy_feature_flags sy_feature_flags_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_feature_flags
    ADD CONSTRAINT sy_feature_flags_pkey PRIMARY KEY (id);


--
-- Name: sy_settings sy_settings_key_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_settings
    ADD CONSTRAINT sy_settings_key_key UNIQUE (key);


--
-- Name: sy_settings sy_settings_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sy_settings
    ADD CONSTRAINT sy_settings_pkey PRIMARY KEY (id);


--
-- Name: te_bank_accounts te_bank_accounts_account_number_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_bank_accounts
    ADD CONSTRAINT te_bank_accounts_account_number_key UNIQUE (account_number);


--
-- Name: te_bank_accounts te_bank_accounts_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_bank_accounts
    ADD CONSTRAINT te_bank_accounts_pkey PRIMARY KEY (id);


--
-- Name: te_bank_transactions te_bank_transactions_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_bank_transactions
    ADD CONSTRAINT te_bank_transactions_pkey PRIMARY KEY (id);


--
-- Name: te_cash_closings te_cash_closings_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_closings
    ADD CONSTRAINT te_cash_closings_pkey PRIMARY KEY (id);


--
-- Name: te_cash_movements te_cash_movements_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_movements
    ADD CONSTRAINT te_cash_movements_pkey PRIMARY KEY (id);


--
-- Name: te_cash_registers te_cash_registers_name_key; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_registers
    ADD CONSTRAINT te_cash_registers_name_key UNIQUE (name);


--
-- Name: te_cash_registers te_cash_registers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_registers
    ADD CONSTRAINT te_cash_registers_pkey PRIMARY KEY (id);


--
-- Name: te_treasury_transfers te_treasury_transfers_pkey; Type: CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_treasury_transfers
    ADD CONSTRAINT te_treasury_transfers_pkey PRIMARY KEY (id);


--
-- Name: idx_ac_accounts_parent; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_accounts_parent ON codexly.ac_accounts USING btree (parent_id);


--
-- Name: idx_ac_expenses_period; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_expenses_period ON codexly.ac_expenses USING btree (fiscal_period_id);


--
-- Name: idx_ac_ji_account; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_ji_account ON codexly.ac_journal_items USING btree (account_id);


--
-- Name: idx_ac_ji_journal; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_ji_journal ON codexly.ac_journal_items USING btree (journal_id);


--
-- Name: idx_ac_journals_period; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_journals_period ON codexly.ac_journals USING btree (fiscal_period_id);


--
-- Name: idx_ac_journals_reference; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ac_journals_reference ON codexly.ac_journals USING btree (reference_id);


--
-- Name: idx_bi_cn_invoice; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_bi_cn_invoice ON codexly.bi_credit_notes USING btree (invoice_id);


--
-- Name: idx_bi_invoices_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_bi_invoices_order ON codexly.bi_invoices USING btree (order_id);


--
-- Name: idx_bi_items_invoice; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_bi_items_invoice ON codexly.bi_invoice_items USING btree (invoice_id);


--
-- Name: idx_ca_products_brand; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_products_brand ON codexly.ca_products USING btree (brand_id);


--
-- Name: idx_ca_products_slug; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_products_slug ON codexly.ca_products USING btree (slug);


--
-- Name: idx_ca_products_subcategory; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_products_subcategory ON codexly.ca_products USING btree (subcategory_id);


--
-- Name: idx_ca_products_supplier; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_products_supplier ON codexly.ca_products USING btree (supplier_id);


--
-- Name: idx_ca_reviews_product; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_reviews_product ON codexly.ca_reviews USING btree (product_id);


--
-- Name: idx_ca_variants_product; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ca_variants_product ON codexly.ca_variants USING btree (product_id);


--
-- Name: idx_co_commissions_period; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_co_commissions_period ON codexly.co_commissions USING btree (fiscal_period_id);


--
-- Name: idx_co_commissions_seller; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_co_commissions_seller ON codexly.co_commissions USING btree (seller_id);


--
-- Name: idx_co_cr_seller; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_co_cr_seller ON codexly.co_commission_rules USING btree (seller_id);


--
-- Name: idx_co_cr_variant; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_co_cr_variant ON codexly.co_commission_rules USING btree (variant_id);


--
-- Name: idx_co_items_commission; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_co_items_commission ON codexly.co_commission_items USING btree (commission_id);


--
-- Name: idx_cr_addresses_cust; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_cr_addresses_cust ON codexly.cr_addresses USING btree (customer_id);


--
-- Name: idx_cr_tickets_assigned; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_cr_tickets_assigned ON codexly.cr_tickets USING btree (assigned_to);


--
-- Name: idx_cr_tickets_customer; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_cr_tickets_customer ON codexly.cr_tickets USING btree (customer_id);


--
-- Name: idx_ia_audit_logs_entity; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_audit_logs_entity ON codexly.ia_audit_logs USING btree (entity, entity_id);


--
-- Name: idx_ia_audit_logs_user; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_audit_logs_user ON codexly.ia_audit_logs USING btree (user_id);


--
-- Name: idx_ia_audit_logs_user_id; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_audit_logs_user_id ON codexly.ia_audit_logs USING btree (user_id);


--
-- Name: idx_ia_otp_user_id; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_otp_user_id ON codexly.ia_otp USING btree (user_id);


--
-- Name: idx_ia_permissions_role; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_permissions_role ON codexly.ia_permissions USING btree (role_id);


--
-- Name: idx_ia_sessions_user_id; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_sessions_user_id ON codexly.ia_sessions USING btree (user_id);


--
-- Name: idx_ia_user_roles_user_id; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_user_roles_user_id ON codexly.ia_user_roles USING btree (user_id);


--
-- Name: idx_ia_users_people_id; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_ia_users_people_id ON codexly.ia_users USING btree (staff_id);


--
-- Name: idx_in_imov_item; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_imov_item ON codexly.in_item_movements USING btree (item_id);


--
-- Name: idx_in_items_sn; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_items_sn ON codexly.in_items USING btree (serial_number);


--
-- Name: idx_in_items_variant; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_items_variant ON codexly.in_items USING btree (variant_id);


--
-- Name: idx_in_smov_reference; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_smov_reference ON codexly.in_stock_movements USING btree (reference_id);


--
-- Name: idx_in_smov_stock; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_smov_stock ON codexly.in_stock_movements USING btree (stock_id);


--
-- Name: idx_in_sn_status; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_sn_status ON codexly.in_serial_numbers USING btree (status);


--
-- Name: idx_in_sn_variant; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_sn_variant ON codexly.in_serial_numbers USING btree (variant_id);


--
-- Name: idx_in_sn_warehouse; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_sn_warehouse ON codexly.in_serial_numbers USING btree (warehouse_id);


--
-- Name: idx_in_stock_variant; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_stock_variant ON codexly.in_stock USING btree (variant_id);


--
-- Name: idx_in_stock_warehouse; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_in_stock_warehouse ON codexly.in_stock USING btree (warehouse_id);


--
-- Name: idx_lo_fo_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_lo_fo_order ON codexly.lo_fulfillment_orders USING btree (order_id);


--
-- Name: idx_lo_shipments_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_lo_shipments_order ON codexly.lo_shipments USING btree (order_id);


--
-- Name: idx_lo_shiptrack_shipment; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_lo_shiptrack_shipment ON codexly.lo_shipment_tracking USING btree (shipment_id);


--
-- Name: idx_no_notifications_read; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_no_notifications_read ON codexly.no_notifications USING btree (user_id, read);


--
-- Name: idx_no_notifications_user; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_no_notifications_user ON codexly.no_notifications USING btree (user_id);


--
-- Name: idx_pa_refunds_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pa_refunds_order ON codexly.pa_refunds USING btree (order_id);


--
-- Name: idx_pa_refunds_tx; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pa_refunds_tx ON codexly.pa_refunds USING btree (transaction_id);


--
-- Name: idx_pa_tx_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pa_tx_order ON codexly.pa_transactions USING btree (order_id);


--
-- Name: idx_pu_gr_purchase; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pu_gr_purchase ON codexly.pu_goods_receipts USING btree (purchase_order_id);


--
-- Name: idx_pu_pi_purchase; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pu_pi_purchase ON codexly.pu_purchase_items USING btree (purchase_order_id);


--
-- Name: idx_pu_po_supplier; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pu_po_supplier ON codexly.pu_purchase_orders USING btree (supplier_id);


--
-- Name: idx_pu_sr_po; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pu_sr_po ON codexly.pu_supplier_returns USING btree (purchase_order_id);


--
-- Name: idx_pu_sri_return; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_pu_sri_return ON codexly.pu_supplier_return_items USING btree (supplier_return_id);


--
-- Name: idx_re_returns_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_re_returns_order ON codexly.re_returns USING btree (order_id);


--
-- Name: idx_re_ri_return; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_re_ri_return ON codexly.re_return_items USING btree (return_id);


--
-- Name: idx_re_warranties_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_re_warranties_order ON codexly.re_warranties USING btree (order_id);


--
-- Name: idx_re_warranties_product; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_re_warranties_product ON codexly.re_warranties USING btree (product_id);


--
-- Name: idx_rp_kpi_name_period; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_rp_kpi_name_period ON codexly.rp_kpi_metrics USING btree (name, period_from, period_to);


--
-- Name: idx_rp_snapshots_type; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_rp_snapshots_type ON codexly.rp_snapshots USING btree (type, period_from, period_to);


--
-- Name: idx_sa_carts_customer; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_carts_customer ON codexly.sa_carts USING btree (customer_id);


--
-- Name: idx_sa_oi_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_oi_order ON codexly.sa_order_items USING btree (order_id);


--
-- Name: idx_sa_oi_variant; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_oi_variant ON codexly.sa_order_items USING btree (variant_id);


--
-- Name: idx_sa_om_order; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_om_order ON codexly.sa_order_movements USING btree (order_id);


--
-- Name: idx_sa_orders_customer; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_orders_customer ON codexly.sa_orders USING btree (customer_id);


--
-- Name: idx_sa_orders_seller; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_orders_seller ON codexly.sa_orders USING btree (seller_id);


--
-- Name: idx_sa_orders_status; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_orders_status ON codexly.sa_orders USING btree (status);


--
-- Name: idx_sa_quotes_customer; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_quotes_customer ON codexly.sa_quotes USING btree (customer_id);


--
-- Name: idx_sa_quotes_status; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_sa_quotes_status ON codexly.sa_quotes USING btree (status);


--
-- Name: idx_te_bank_tx_account; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_te_bank_tx_account ON codexly.te_bank_transactions USING btree (bank_account_id);


--
-- Name: idx_te_cash_mov_register; Type: INDEX; Schema: codexly; Owner: -
--

CREATE INDEX idx_te_cash_mov_register ON codexly.te_cash_movements USING btree (cash_register_id);


--
-- Name: ac_accounts ac_accounts_parent_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_accounts
    ADD CONSTRAINT ac_accounts_parent_id_fkey FOREIGN KEY (parent_id) REFERENCES codexly.ac_accounts(id);


--
-- Name: ac_expenses ac_expenses_fiscal_period_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_expenses
    ADD CONSTRAINT ac_expenses_fiscal_period_id_fkey FOREIGN KEY (fiscal_period_id) REFERENCES codexly.ac_fiscal_periods(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ac_journal_items ac_journal_items_account_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journal_items
    ADD CONSTRAINT ac_journal_items_account_id_fkey FOREIGN KEY (account_id) REFERENCES codexly.ac_accounts(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ac_journal_items ac_journal_items_cost_center_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journal_items
    ADD CONSTRAINT ac_journal_items_cost_center_id_fkey FOREIGN KEY (cost_center_id) REFERENCES codexly.ac_cost_centers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ac_journal_items ac_journal_items_journal_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journal_items
    ADD CONSTRAINT ac_journal_items_journal_id_fkey FOREIGN KEY (journal_id) REFERENCES codexly.ac_journals(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ac_journals ac_journals_fiscal_period_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journals
    ADD CONSTRAINT ac_journals_fiscal_period_id_fkey FOREIGN KEY (fiscal_period_id) REFERENCES codexly.ac_fiscal_periods(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ac_journals ac_journals_reversed_by_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ac_journals
    ADD CONSTRAINT ac_journals_reversed_by_id_fkey FOREIGN KEY (reversed_by_id) REFERENCES codexly.ac_journals(id);


--
-- Name: bi_credit_notes bi_credit_notes_invoice_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_credit_notes
    ADD CONSTRAINT bi_credit_notes_invoice_id_fkey FOREIGN KEY (invoice_id) REFERENCES codexly.bi_invoices(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: bi_invoice_items bi_invoice_items_invoice_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoice_items
    ADD CONSTRAINT bi_invoice_items_invoice_id_fkey FOREIGN KEY (invoice_id) REFERENCES codexly.bi_invoices(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: bi_invoices bi_invoices_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoices
    ADD CONSTRAINT bi_invoices_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: bi_invoices bi_invoices_resolution_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.bi_invoices
    ADD CONSTRAINT bi_invoices_resolution_id_fkey FOREIGN KEY (resolution_id) REFERENCES codexly.bi_resolutions(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ca_product_descriptions ca_product_descriptions_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_descriptions
    ADD CONSTRAINT ca_product_descriptions_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_product_spec_options ca_product_spec_options_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_options
    ADD CONSTRAINT ca_product_spec_options_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_product_spec_options ca_product_spec_options_spec_option_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_options
    ADD CONSTRAINT ca_product_spec_options_spec_option_id_fkey FOREIGN KEY (spec_option_id) REFERENCES codexly.ca_spec_options(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_product_spec_types ca_product_spec_types_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_types
    ADD CONSTRAINT ca_product_spec_types_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_product_spec_types ca_product_spec_types_spec_type_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_product_spec_types
    ADD CONSTRAINT ca_product_spec_types_spec_type_id_fkey FOREIGN KEY (spec_type_id) REFERENCES codexly.ca_spec_types(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_products ca_products_brand_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_brand_id_fkey FOREIGN KEY (brand_id) REFERENCES codexly.ca_brands(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ca_products ca_products_subcategory_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_subcategory_id_fkey FOREIGN KEY (subcategory_id) REFERENCES codexly.ca_subcategories(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ca_products ca_products_supplier_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_products
    ADD CONSTRAINT ca_products_supplier_id_fkey FOREIGN KEY (supplier_id) REFERENCES codexly.ca_suppliers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ca_reviews ca_reviews_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_reviews
    ADD CONSTRAINT ca_reviews_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: ca_reviews ca_reviews_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_reviews
    ADD CONSTRAINT ca_reviews_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_spec_options ca_spec_options_spec_type_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_spec_options
    ADD CONSTRAINT ca_spec_options_spec_type_id_fkey FOREIGN KEY (spec_type_id) REFERENCES codexly.ca_spec_types(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_subcategories ca_subcategories_category_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_subcategories
    ADD CONSTRAINT ca_subcategories_category_id_fkey FOREIGN KEY (category_id) REFERENCES codexly.ca_categories(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ca_variant_images ca_variant_images_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_images
    ADD CONSTRAINT ca_variant_images_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_variant_spec_options ca_variant_spec_options_spec_option_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_spec_options
    ADD CONSTRAINT ca_variant_spec_options_spec_option_id_fkey FOREIGN KEY (spec_option_id) REFERENCES codexly.ca_spec_options(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_variant_spec_options ca_variant_spec_options_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variant_spec_options
    ADD CONSTRAINT ca_variant_spec_options_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ca_variants ca_variants_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ca_variants
    ADD CONSTRAINT ca_variants_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: co_commission_items co_commission_items_commission_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commission_items
    ADD CONSTRAINT co_commission_items_commission_id_fkey FOREIGN KEY (commission_id) REFERENCES codexly.co_commissions(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: co_commission_items co_commission_items_order_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commission_items
    ADD CONSTRAINT co_commission_items_order_item_id_fkey FOREIGN KEY (order_item_id) REFERENCES codexly.sa_order_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: co_commissions co_commissions_fiscal_period_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commissions
    ADD CONSTRAINT co_commissions_fiscal_period_id_fkey FOREIGN KEY (fiscal_period_id) REFERENCES codexly.ac_fiscal_periods(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: co_commissions co_commissions_reversed_by_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commissions
    ADD CONSTRAINT co_commissions_reversed_by_id_fkey FOREIGN KEY (reversed_by_id) REFERENCES codexly.co_commissions(id);


--
-- Name: co_commissions co_commissions_seller_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.co_commissions
    ADD CONSTRAINT co_commissions_seller_id_fkey FOREIGN KEY (seller_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: cr_addresses cr_addresses_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_addresses
    ADD CONSTRAINT cr_addresses_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: cr_customer_notes cr_customer_notes_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customer_notes
    ADD CONSTRAINT cr_customer_notes_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: cr_customers cr_customers_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_customers
    ADD CONSTRAINT cr_customers_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: cr_leads cr_leads_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_leads
    ADD CONSTRAINT cr_leads_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: cr_ticket_messages cr_ticket_messages_ticket_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_ticket_messages
    ADD CONSTRAINT cr_ticket_messages_ticket_id_fkey FOREIGN KEY (ticket_id) REFERENCES codexly.cr_tickets(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: cr_tickets cr_tickets_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.cr_tickets
    ADD CONSTRAINT cr_tickets_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: ia_api_keys ia_api_keys_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_api_keys
    ADD CONSTRAINT ia_api_keys_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_options ia_options_module_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_options
    ADD CONSTRAINT ia_options_module_id_fkey FOREIGN KEY (module_id) REFERENCES codexly.ia_modules(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_otp ia_otp_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_otp
    ADD CONSTRAINT ia_otp_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_permissions ia_permissions_role_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_permissions
    ADD CONSTRAINT ia_permissions_role_id_fkey FOREIGN KEY (role_id) REFERENCES codexly.ia_roles(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_role_modules ia_role_modules_module_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_modules
    ADD CONSTRAINT ia_role_modules_module_id_fkey FOREIGN KEY (module_id) REFERENCES codexly.ia_modules(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_role_modules ia_role_modules_role_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_modules
    ADD CONSTRAINT ia_role_modules_role_id_fkey FOREIGN KEY (role_id) REFERENCES codexly.ia_roles(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_role_options ia_role_options_option_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_options
    ADD CONSTRAINT ia_role_options_option_id_fkey FOREIGN KEY (option_id) REFERENCES codexly.ia_options(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_role_options ia_role_options_role_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_role_options
    ADD CONSTRAINT ia_role_options_role_id_fkey FOREIGN KEY (role_id) REFERENCES codexly.ia_roles(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_sessions ia_sessions_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_sessions
    ADD CONSTRAINT ia_sessions_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_user_roles ia_user_roles_role_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_user_roles
    ADD CONSTRAINT ia_user_roles_role_id_fkey FOREIGN KEY (role_id) REFERENCES codexly.ia_roles(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_user_roles ia_user_roles_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_user_roles
    ADD CONSTRAINT ia_user_roles_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: ia_users ia_users_people_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.ia_users
    ADD CONSTRAINT ia_users_people_id_fkey FOREIGN KEY (staff_id) REFERENCES codexly.ia_staff(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: in_adjustment_items in_adjustment_items_adjustment_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_adjustment_items
    ADD CONSTRAINT in_adjustment_items_adjustment_id_fkey FOREIGN KEY (adjustment_id) REFERENCES codexly.in_adjustments(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: in_adjustment_items in_adjustment_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_adjustment_items
    ADD CONSTRAINT in_adjustment_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_adjustments in_adjustments_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_adjustments
    ADD CONSTRAINT in_adjustments_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_item_movements in_item_movements_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_item_movements
    ADD CONSTRAINT in_item_movements_item_id_fkey FOREIGN KEY (item_id) REFERENCES codexly.in_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_items in_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_items
    ADD CONSTRAINT in_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_items in_items_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_items
    ADD CONSTRAINT in_items_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_serial_numbers in_serial_numbers_order_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_serial_numbers
    ADD CONSTRAINT in_serial_numbers_order_item_id_fkey FOREIGN KEY (order_item_id) REFERENCES codexly.sa_order_items(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: in_serial_numbers in_serial_numbers_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_serial_numbers
    ADD CONSTRAINT in_serial_numbers_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_stock_movements in_stock_movements_stock_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock_movements
    ADD CONSTRAINT in_stock_movements_stock_id_fkey FOREIGN KEY (stock_id) REFERENCES codexly.in_stock(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_stock_movements in_stock_movements_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock_movements
    ADD CONSTRAINT in_stock_movements_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_stock_movements in_stock_movements_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock_movements
    ADD CONSTRAINT in_stock_movements_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_stock in_stock_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock
    ADD CONSTRAINT in_stock_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_stock in_stock_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_stock
    ADD CONSTRAINT in_stock_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_transfer_items in_transfer_items_transfer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfer_items
    ADD CONSTRAINT in_transfer_items_transfer_id_fkey FOREIGN KEY (transfer_id) REFERENCES codexly.in_transfers(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: in_transfer_items in_transfer_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfer_items
    ADD CONSTRAINT in_transfer_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_transfers in_transfers_from_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfers
    ADD CONSTRAINT in_transfers_from_warehouse_id_fkey FOREIGN KEY (from_warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: in_transfers in_transfers_to_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.in_transfers
    ADD CONSTRAINT in_transfers_to_warehouse_id_fkey FOREIGN KEY (to_warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: lo_fulfillment_items lo_fulfillment_items_fulfillment_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_items
    ADD CONSTRAINT lo_fulfillment_items_fulfillment_order_id_fkey FOREIGN KEY (fulfillment_order_id) REFERENCES codexly.lo_fulfillment_orders(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: lo_fulfillment_items lo_fulfillment_items_order_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_items
    ADD CONSTRAINT lo_fulfillment_items_order_item_id_fkey FOREIGN KEY (order_item_id) REFERENCES codexly.sa_order_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: lo_fulfillment_orders lo_fulfillment_orders_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_orders
    ADD CONSTRAINT lo_fulfillment_orders_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: lo_fulfillment_orders lo_fulfillment_orders_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_fulfillment_orders
    ADD CONSTRAINT lo_fulfillment_orders_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: lo_shipment_tracking lo_shipment_tracking_shipment_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_shipment_tracking
    ADD CONSTRAINT lo_shipment_tracking_shipment_id_fkey FOREIGN KEY (shipment_id) REFERENCES codexly.lo_shipments(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: lo_shipments lo_shipments_courier_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_shipments
    ADD CONSTRAINT lo_shipments_courier_id_fkey FOREIGN KEY (courier_id) REFERENCES codexly.lo_couriers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: lo_shipments lo_shipments_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.lo_shipments
    ADD CONSTRAINT lo_shipments_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: no_notifications no_notifications_user_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.no_notifications
    ADD CONSTRAINT no_notifications_user_id_fkey FOREIGN KEY (user_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: pa_refunds pa_refunds_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_refunds
    ADD CONSTRAINT pa_refunds_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pa_refunds pa_refunds_transaction_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_refunds
    ADD CONSTRAINT pa_refunds_transaction_id_fkey FOREIGN KEY (transaction_id) REFERENCES codexly.pa_transactions(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pa_transactions pa_transactions_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_transactions
    ADD CONSTRAINT pa_transactions_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pa_transactions pa_transactions_payment_method_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pa_transactions
    ADD CONSTRAINT pa_transactions_payment_method_id_fkey FOREIGN KEY (payment_method_id) REFERENCES codexly.pa_payment_methods(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_goods_receipt_items pu_goods_receipt_items_goods_receipt_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipt_items
    ADD CONSTRAINT pu_goods_receipt_items_goods_receipt_id_fkey FOREIGN KEY (goods_receipt_id) REFERENCES codexly.pu_goods_receipts(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: pu_goods_receipt_items pu_goods_receipt_items_purchase_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipt_items
    ADD CONSTRAINT pu_goods_receipt_items_purchase_item_id_fkey FOREIGN KEY (purchase_item_id) REFERENCES codexly.pu_purchase_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_goods_receipts pu_goods_receipts_purchase_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipts
    ADD CONSTRAINT pu_goods_receipts_purchase_order_id_fkey FOREIGN KEY (purchase_order_id) REFERENCES codexly.pu_purchase_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_goods_receipts pu_goods_receipts_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_goods_receipts
    ADD CONSTRAINT pu_goods_receipts_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_purchase_items pu_purchase_items_purchase_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_purchase_items
    ADD CONSTRAINT pu_purchase_items_purchase_order_id_fkey FOREIGN KEY (purchase_order_id) REFERENCES codexly.pu_purchase_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_purchase_items pu_purchase_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_purchase_items
    ADD CONSTRAINT pu_purchase_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_purchase_orders pu_purchase_orders_supplier_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_purchase_orders
    ADD CONSTRAINT pu_purchase_orders_supplier_id_fkey FOREIGN KEY (supplier_id) REFERENCES codexly.ca_suppliers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_supplier_invoices pu_supplier_invoices_purchase_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_invoices
    ADD CONSTRAINT pu_supplier_invoices_purchase_order_id_fkey FOREIGN KEY (purchase_order_id) REFERENCES codexly.pu_purchase_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: pu_supplier_return_items pu_supplier_return_items_supplier_return_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_return_items
    ADD CONSTRAINT pu_supplier_return_items_supplier_return_id_fkey FOREIGN KEY (supplier_return_id) REFERENCES codexly.pu_supplier_returns(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: pu_supplier_returns pu_supplier_returns_purchase_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.pu_supplier_returns
    ADD CONSTRAINT pu_supplier_returns_purchase_order_id_fkey FOREIGN KEY (purchase_order_id) REFERENCES codexly.pu_purchase_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_return_items re_return_items_order_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_return_items
    ADD CONSTRAINT re_return_items_order_item_id_fkey FOREIGN KEY (order_item_id) REFERENCES codexly.sa_order_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_return_items re_return_items_replacement_order_item_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_return_items
    ADD CONSTRAINT re_return_items_replacement_order_item_id_fkey FOREIGN KEY (replacement_order_item_id) REFERENCES codexly.sa_order_items(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_return_items re_return_items_return_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_return_items
    ADD CONSTRAINT re_return_items_return_id_fkey FOREIGN KEY (return_id) REFERENCES codexly.re_returns(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: re_returns re_returns_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_returns
    ADD CONSTRAINT re_returns_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_warranties re_warranties_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranties
    ADD CONSTRAINT re_warranties_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.ia_staff(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_warranties re_warranties_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranties
    ADD CONSTRAINT re_warranties_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_warranties re_warranties_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranties
    ADD CONSTRAINT re_warranties_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_warranty_claims re_warranty_claims_return_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranty_claims
    ADD CONSTRAINT re_warranty_claims_return_id_fkey FOREIGN KEY (return_id) REFERENCES codexly.re_returns(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: re_warranty_claims re_warranty_claims_warranty_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.re_warranty_claims
    ADD CONSTRAINT re_warranty_claims_warranty_id_fkey FOREIGN KEY (warranty_id) REFERENCES codexly.re_warranties(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_cart_items sa_cart_items_cart_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_cart_items
    ADD CONSTRAINT sa_cart_items_cart_id_fkey FOREIGN KEY (cart_id) REFERENCES codexly.sa_carts(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_cart_items sa_cart_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_cart_items
    ADD CONSTRAINT sa_cart_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_carts sa_carts_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_carts
    ADD CONSTRAINT sa_carts_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_coupon_redemptions sa_coupon_redemptions_coupon_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupon_redemptions
    ADD CONSTRAINT sa_coupon_redemptions_coupon_id_fkey FOREIGN KEY (coupon_id) REFERENCES codexly.sa_coupons(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_coupon_redemptions sa_coupon_redemptions_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupon_redemptions
    ADD CONSTRAINT sa_coupon_redemptions_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.ia_staff(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_coupon_redemptions sa_coupon_redemptions_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_coupon_redemptions
    ADD CONSTRAINT sa_coupon_redemptions_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_order_items sa_order_items_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_items
    ADD CONSTRAINT sa_order_items_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_order_items sa_order_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_items
    ADD CONSTRAINT sa_order_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_order_items sa_order_items_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_items
    ADD CONSTRAINT sa_order_items_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_order_movements sa_order_movements_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_order_movements
    ADD CONSTRAINT sa_order_movements_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_orders sa_orders_coupon_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_orders
    ADD CONSTRAINT sa_orders_coupon_id_fkey FOREIGN KEY (coupon_id) REFERENCES codexly.sa_coupons(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_orders sa_orders_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_orders
    ADD CONSTRAINT sa_orders_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_orders sa_orders_seller_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_orders
    ADD CONSTRAINT sa_orders_seller_id_fkey FOREIGN KEY (seller_id) REFERENCES codexly.ia_users(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_quote_items sa_quote_items_quote_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quote_items
    ADD CONSTRAINT sa_quote_items_quote_id_fkey FOREIGN KEY (quote_id) REFERENCES codexly.sa_quotes(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_quote_items sa_quote_items_variant_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quote_items
    ADD CONSTRAINT sa_quote_items_variant_id_fkey FOREIGN KEY (variant_id) REFERENCES codexly.ca_variants(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_quote_items sa_quote_items_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quote_items
    ADD CONSTRAINT sa_quote_items_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: sa_quotes sa_quotes_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quotes
    ADD CONSTRAINT sa_quotes_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: sa_quotes sa_quotes_order_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_quotes
    ADD CONSTRAINT sa_quotes_order_id_fkey FOREIGN KEY (order_id) REFERENCES codexly.sa_orders(id) ON UPDATE CASCADE ON DELETE SET NULL;


--
-- Name: sa_wishlist_items sa_wishlist_items_product_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlist_items
    ADD CONSTRAINT sa_wishlist_items_product_id_fkey FOREIGN KEY (product_id) REFERENCES codexly.ca_products(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_wishlist_items sa_wishlist_items_wishlist_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlist_items
    ADD CONSTRAINT sa_wishlist_items_wishlist_id_fkey FOREIGN KEY (wishlist_id) REFERENCES codexly.sa_wishlists(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: sa_wishlists sa_wishlists_customer_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.sa_wishlists
    ADD CONSTRAINT sa_wishlists_customer_id_fkey FOREIGN KEY (customer_id) REFERENCES codexly.cr_customers(id) ON UPDATE CASCADE ON DELETE CASCADE;


--
-- Name: te_bank_transactions te_bank_transactions_bank_account_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_bank_transactions
    ADD CONSTRAINT te_bank_transactions_bank_account_id_fkey FOREIGN KEY (bank_account_id) REFERENCES codexly.te_bank_accounts(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_cash_closings te_cash_closings_cash_register_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_closings
    ADD CONSTRAINT te_cash_closings_cash_register_id_fkey FOREIGN KEY (cash_register_id) REFERENCES codexly.te_cash_registers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_cash_movements te_cash_movements_cash_register_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_movements
    ADD CONSTRAINT te_cash_movements_cash_register_id_fkey FOREIGN KEY (cash_register_id) REFERENCES codexly.te_cash_registers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_cash_registers te_cash_registers_warehouse_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_cash_registers
    ADD CONSTRAINT te_cash_registers_warehouse_id_fkey FOREIGN KEY (warehouse_id) REFERENCES codexly.in_warehouses(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_treasury_transfers te_treasury_transfers_from_account_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_treasury_transfers
    ADD CONSTRAINT te_treasury_transfers_from_account_id_fkey FOREIGN KEY (from_account_id) REFERENCES codexly.te_bank_accounts(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_treasury_transfers te_treasury_transfers_from_register_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_treasury_transfers
    ADD CONSTRAINT te_treasury_transfers_from_register_id_fkey FOREIGN KEY (from_register_id) REFERENCES codexly.te_cash_registers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_treasury_transfers te_treasury_transfers_to_account_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_treasury_transfers
    ADD CONSTRAINT te_treasury_transfers_to_account_id_fkey FOREIGN KEY (to_account_id) REFERENCES codexly.te_bank_accounts(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- Name: te_treasury_transfers te_treasury_transfers_to_register_id_fkey; Type: FK CONSTRAINT; Schema: codexly; Owner: -
--

ALTER TABLE ONLY codexly.te_treasury_transfers
    ADD CONSTRAINT te_treasury_transfers_to_register_id_fkey FOREIGN KEY (to_register_id) REFERENCES codexly.te_cash_registers(id) ON UPDATE CASCADE ON DELETE RESTRICT;


--
-- PostgreSQL database dump complete
--


