package com.app.relayhook.SeederService;

import com.app.relayhook.Models.SystemIntegrations;
import com.app.relayhook.Repository.SystemIntegrationsRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class MasterSeeder implements CommandLineRunner {

        @Autowired
        private SystemIntegrationsRepository systemIntegrationsRepository;

        @Override
        public void run(String... args) {
                for (String arg : args) {

                        if (arg.equalsIgnoreCase("seed=systemIntegration")) {
                                seedSystemIntegrations();
                        }

                        if (arg.equalsIgnoreCase("seed=products")) {
                                seedDraftWorkflows();
                        }

                        if (arg.equalsIgnoreCase("seed=all")) {
                                seedAll();
                        }
                }
        }

        private void seedSystemIntegrations() {
                System.out.println(">>> RUNNING SystemIntegrations SEEDER <<<");
                systemIntegrationsRepository.deleteAll();
                List<SystemIntegrations> integrations = new ArrayList<>();

                integrations.add(new SystemIntegrations(
                                null,
                                "gmail",
                                true,
                                "https://upload.wikimedia.org/wikipedia/commons/4/4e/Gmail_Icon.png",
                                Arrays.asList("email", "google"),
                                Map.of(
                                                "scope",
                                                "https://www.googleapis.com/auth/gmail.send https://www.googleapis.com/auth/gmail.readonly",
                                                "token_type", "",
                                                "expiry_date", "",
                                                "access_type", "",
                                                "refresh_token", ""),
                                "Gmail email integration for sending and reading mail.",
                                "OAuth2",
                                "v1",
                                "https://www.googleapis.com/gmail/v1",
                                "gmail",
                                "",
                                null,
                                null));

                // integrations.add(new SystemIntegrations(
                // null,
                // "pdfparser",
                // true,
                // "https://imgs.search.brave.com/d-VblQdPD-JOqxE2C7qjEKNY0-aOMm2nQSC46sIwvkg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pbWdz/LnNlYXJjaC5icmF2/ZS5jb20vMzJvRVlx/TTEzMlZRc0Z5LVpE/RkpHM0s0ckVZWWJD/N1ZHWWVNSkpZYThq/ay9yczpmaXQ6NTAw/OjA6MDowL2c6Y2Uv/YUhSMGNITTZMeTkz/ZDNjdS9hMkZzYVM1/dmNtY3ZkRzl2L2JI/TXZjR1JtTFhCaGNu/TmwvY2k5cGJXRm5a/WE12Y0dSbS9MWEJo/Y25ObGNpMXNiMmR2/L0xuTjJadw",
                // Arrays.asList("pdf read"),
                // Map.of(
                // "scope", "read pdf texts"
                // ),
                // "Pdf Parsers for reading",
                // "no token",
                // "v1",
                // "",
                // "pdfparser",
                // "",
                // null,
                // null));

                integrations.add(new SystemIntegrations(
                                null,
                                "apollo",
                                true,
                                "https://imgs.search.brave.com/ijFwPXovBfcDh7SQhzMPhRl2Z09-6Bq-4ULM1hl4PW4/rs:fit:200:200:1:0/g:ce/aHR0cHM6Ly9saDMu/Z29vZ2xldXNlcmNv/bnRlbnQuY29tLzY4/THBEWVg2VmFUQktm/dFFkZEJVRXdlN0dp/cmI2US00bWwxOFg1/NHN6bUg4ejZhVzVt/Y3FFLUMxLUw0N2pT/R1U3aWtZSmw0OG1y/MElWZkt5bVR0RU1k/OEI9czEyOC1yai1z/YzB4MDBmZmZmZmY",
                                Arrays.asList("leads"),
                                Map.of(
                                                "api_key", ""),
                                "Apollo CRM integration for lead management and customer insights.",
                                "api key",
                                "v1",
                                "https://api.apollo.io/v1",
                                "apollo",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "twilio",
                                true,
                                "https://imgs.search.brave.com/LNYqI143S-RS76yyeNWo0RL2b-g_XjQmBzDv2zDVDOg/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pbWcu/aWNvbnM4LmNvbS9l/eHRlcm5hbC10YWwt/cmV2aXZvLXNoYWRv/dy10YWwtcmV2aXZv/LzEyMDAvZXh0ZXJu/YWwtdHdpbGlvLWlz/LWEtY2xvdWQtY29t/bXVuaWNhdGlvbnMt/cGxhdGZvcm0tYXMt/YS1zZXJ2aWNlLWNv/bXBhbnktbG9nby1z/aGFkb3ctdGFsLXJl/dml2by5qcGc",
                                Arrays.asList("sms", "call"),
                                Map.of(
                                                "accountSid", "",
                                                "authToken", ""),
                                "Twilio Integration for sms/call",
                                "token",
                                "v1",
                                "https://twilio.com",
                                "twilio",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "postgres",
                                true,
                                "https://imgs.search.brave.com/86NRwygvRbvn3nZj5l7Ob62niTPFPgx2f_nvVru6QyY/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9jZG4u/aWNvbnNjb3V0LmNv/bS9pY29uL2ZyZWUv/cG5nLTI1Ni9mcmVl/LXBvc3RncmVzcWwt/aWNvbi1zdmctZG93/bmxvYWQtcG5nLTEx/NzUxMjAucG5nP2Y9/d2VicCZ3PTI1Ng",
                                Arrays.asList(""),
                                Map.of(
                                                "host", "",
                                                "port", 0,
                                                "databaseName", "",
                                                "userName", "",
                                                "password", "",
                                                "ssl", false),
                                "Postgres Cloud",
                                "tokenized",
                                "v1",
                                "https://postgres.com/",
                                "postgres",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "openai",
                                true,
                                "https://imgs.search.brave.com/Bfi1b826AMn-8-jGFIcjMlq-kct3_ynA_8AH0bpx5o0/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9zdGF0/aWMudmVjdGVlenku/Y29tL3N5c3RlbS9y/ZXNvdXJjZXMvdGh1/bWJuYWlscy8wMjQv/NTU4LzgwNS9zbWFs/bC9vcGVuYWktY2hh/dGdwdC1sb2dvLWlj/b24tZnJlZS1wbmcu/cG5n",
                                Arrays.asList(""),
                                Map.of(
                                                "api_key", ""),
                                "Open AI Integration",
                                "tokens",
                                "v1",
                                "https://openai.com/",
                                "openai",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "gemini",
                                true,
                                "https://imgs.search.brave.com/5CRi-dMHVaMGbVu8O10O2u_y-uwmc2hL8lbkkrU4bNc/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pLnBp/bmltZy5jb20vb3Jp/Z2luYWxzLzIyLzg4/LzY0LzIyODg2NDc4/NjdlM2QyYjIyN2M0/OTc4NDBhN2Y5MTlk/LmpwZw",
                                Arrays.asList(""),
                                Map.of(
                                                "api_key", ""),
                                "Gemini AI Integration",
                                "tokens",
                                "v1",
                                "https://gemini.com/",
                                "gemini",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "telegram",
                                true,
                                "https://upload.wikimedia.org/wikipedia/commons/8/82/Telegram_logo.svg",
                                Arrays.asList("messaging", "automation", "telegram"),
                                Map.of(
                                                "field", "telegram",
                                                "bot_token", "",
                                                "workflow_url", ""),
                                "Telegram Bot integration for workflow automation and messaging automation.",
                                "BotTokenAuth",
                                "v1",
                                "https://api.telegram.org/",
                                "telegram",
                                "https://yourdomain.com/api/integrations/telegram/callback",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "x",
                                true,
                                "https://upload.wikimedia.org/wikipedia/commons/5/53/X_logo_2023.svg",
                                Arrays.asList("social"),
                                Map.of(
                                                "scopes", "tweet.read,tweet.write",
                                                "consumerKey", "",
                                                "consumerSecret", "",
                                                "accessToken", "",
                                                "accessTokenSecret", ""),
                                "X (Twitter) integration for social posting and analytics.",
                                "OAuth2",
                                "v2",
                                "https://api.twitter.com/",
                                "x",
                                "https://yourdomain.com/api/integrations/x/callback",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "Sandbox (JS Compiler)",
                                true,
                                "https://raw.githubusercontent.com/github/explore/main/topics/javascript/javascript.png",
                                Arrays.asList("developer-tools"),
                                Map.of(
                                                "api_key", ""),
                                "JavaScript code compilation and sandbox execution API.",
                                "none",
                                "v1",
                                "",
                                "sandbox",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "sheets",
                                true,
                                "https://imgs.search.brave.com/DQIIyRSU51I4fKitddvbpMM9bmXvIMb3W6wZIPMcsHQ/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9ja3Rl/Y2hjaGVjay5jb20v/d3AtY29udGVudC91/cGxvYWRzLzIwMjAv/MDgvZ29vZ2xlLXNo/ZWV0cy1sb2dvLVNW/Ry5zdmc",
                                Arrays.asList("google", "spreadsheet"),
                                Map.of(
                                                "scope",
                                                "https://www.googleapis.com/auth/gmail.send https://www.googleapis.com/auth/gmail.readonly",
                                                "token_type", "",
                                                "expiry_date", "",
                                                "access_type", "",
                                                "refresh_token", ""),
                                "Google Sheets API for reading and writing spreadsheets.",
                                "OAuth2",
                                "v4",
                                "https://sheets.googleapis.com/v4",
                                "sheets",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "drive",
                                true,
                                "https://imgs.search.brave.com/_Vsv4okVr-kHuKCV6q1q1XBWWg1l48A1JseJpzfDXvc/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9pMC53/cC5jb20vaTAud3Au/Y29tL2RyaWJiYmxl/LnMzLmFtYXpvbmF3/cy5jb20vdXNlcnMv/MTIyMzUwL3NjcmVl/bnNob3RzLzk1ODQy/Ni9nb29nbGVkcml2/ZV8xeC5wbmc",
                                Arrays.asList("google", "drive"),
                                Map.of(
                                                "scope",
                                                "https://www.googleapis.com/auth/drive.file https://www.googleapis.com/auth/drive.readonly",
                                                "token_type", "",
                                                "expiry_date", "",
                                                "access_type", "",
                                                "refresh_token", ""),
                                "Google Drive API for reading and writing.",
                                "OAuth2",
                                "v4",
                                "https://drive.googleapis.com/v3",
                                "drive",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "anthropic",
                                true,
                                "https://cdn.simpleicons.org/anthropic",
                                Arrays.asList("ai", "llm", "anthropic"),
                                Map.of(
                                                "api_key", "",
                                                "model", ""),
                                "Anthropic Messages API integration for text generation.",
                                "ApiKey",
                                "v1",
                                "https://api.anthropic.com/v1",
                                "anthropic",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "sendgrid",
                                true,
                                "https://cdn.simpleicons.org/sendgrid",
                                Arrays.asList("email", "sendgrid"),
                                Map.of(
                                                "api_key", "",
                                                "from_email", ""),
                                "SendGrid integration for transactional email sending.",
                                "ApiKey",
                                "v3",
                                "https://api.sendgrid.com/v3",
                                "sendgrid",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mailgun",
                                true,
                                "https://cdn.simpleicons.org/mailgun",
                                Arrays.asList("email", "mailgun"),
                                Map.of(
                                                "api_key", "",
                                                "domain", "",
                                                "base_url", "https://api.mailgun.net/v3"),
                                "Mailgun integration for sending emails.",
                                "ApiKey",
                                "v3",
                                "https://api.mailgun.net/v3",
                                "mailgun",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "googlemaps",
                                true,
                                "https://cdn.simpleicons.org/googlemaps",
                                Arrays.asList("maps", "google", "geocoding"),
                                Map.of(
                                                "api_key", ""),
                                "Google Maps Geocoding API integration.",
                                "ApiKey",
                                "v1",
                                "https://maps.googleapis.com/maps/api",
                                "googlemaps",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mapbox",
                                true,
                                "https://cdn.simpleicons.org/mapbox",
                                Arrays.asList("maps", "mapbox", "geocoding"),
                                Map.of(
                                                "access_token", ""),
                                "Mapbox Geocoding API integration.",
                                "ApiKey",
                                "v5",
                                "https://api.mapbox.com/geocoding/v5",
                                "mapbox",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "awss3",
                                true,
                                "https://cdn.simpleicons.org/amazons3",
                                Arrays.asList("aws", "s3", "storage"),
                                Map.of(
                                                "access_key_id", "",
                                                "secret_access_key", "",
                                                "region", "us-east-1",
                                                "bucket", "",
                                                "session_token", ""),
                                "AWS S3 integration for listing, uploading, downloading and deleting objects.",
                                "ApiKey",
                                "v4-signature",
                                "https://s3.<region>.amazonaws.com",
                                "awss3",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "googlecloudstorage",
                                true,
                                "https://cdn.simpleicons.org/googlecloudstorage",
                                Arrays.asList("gcp", "storage", "bucket"),
                                Map.of(
                                                "bucket", "",
                                                "service_account_json", "",
                                                "client_email", "",
                                                "private_key", "",
                                                "project_id", ""),
                                "Google Cloud Storage integration for object operations.",
                                "ServiceAccount",
                                "v1",
                                "https://storage.googleapis.com/storage/v1",
                                "googlecloudstorage",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "github",
                                true,
                                "https://cdn.simpleicons.org/github",
                                Arrays.asList("github", "repo", "issues"),
                                Map.of(
                                                "token", ""),
                                "GitHub REST API integration for repository and issue operations.",
                                "ApiToken",
                                "2022-11-28",
                                "https://api.github.com",
                                "github",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mixpanel",
                                true,
                                "https://cdn.simpleicons.org/mixpanel",
                                Arrays.asList("analytics", "mixpanel", "events"),
                                Map.of(
                                                "project_token", ""),
                                "Mixpanel integration for event tracking and profile updates.",
                                "ApiKey",
                                "v2",
                                "https://api.mixpanel.com",
                                "mixpanel",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "sendgrid",
                                true,
                                "https://cdn.simpleicons.org/sendgrid",
                                Arrays.asList("email", "sendgrid"),
                                Map.of(
                                                "api_key", "",
                                                "from_email", ""),
                                "SendGrid integration for transactional email sending.",
                                "ApiKey",
                                "v3",
                                "https://api.sendgrid.com/v3",
                                "sendgrid",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mailgun",
                                true,
                                "https://cdn.simpleicons.org/mailgun",
                                Arrays.asList("email", "mailgun"),
                                Map.of(
                                                "api_key", "",
                                                "domain", "",
                                                "base_url", "https://api.mailgun.net/v3"),
                                "Mailgun integration for sending emails.",
                                "ApiKey",
                                "v3",
                                "https://api.mailgun.net/v3",
                                "mailgun",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "googlemaps",
                                true,
                                "https://cdn.simpleicons.org/googlemaps",
                                Arrays.asList("maps", "google", "geocoding"),
                                Map.of("api_key", ""),
                                "Google Maps Geocoding API integration.",
                                "ApiKey",
                                "v1",
                                "https://maps.googleapis.com/maps/api",
                                "googlemaps",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mapbox",
                                true,
                                "https://cdn.simpleicons.org/mapbox",
                                Arrays.asList("maps", "mapbox", "geocoding"),
                                Map.of("access_token", ""),
                                "Mapbox Geocoding API integration.",
                                "ApiKey",
                                "v5",
                                "https://api.mapbox.com/geocoding/v5",
                                "mapbox",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "awss3",
                                true,
                                "https://cdn.simpleicons.org/amazons3",
                                Arrays.asList("aws", "s3", "storage"),
                                Map.of(
                                                "access_key_id", "",
                                                "secret_access_key", "",
                                                "region", "us-east-1",
                                                "bucket", "",
                                                "session_token", ""),
                                "AWS S3 integration for listing, uploading, downloading and deleting objects.",
                                "ApiKey",
                                "v4-signature",
                                "https://s3.<region>.amazonaws.com",
                                "awss3",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "googlecloudstorage",
                                true,
                                "https://cdn.simpleicons.org/googlecloudstorage",
                                Arrays.asList("gcp", "storage", "bucket"),
                                Map.of(
                                                "bucket", "",
                                                "service_account_json", "",
                                                "client_email", "",
                                                "private_key", "",
                                                "project_id", ""),
                                "Google Cloud Storage integration for object operations.",
                                "ServiceAccount",
                                "v1",
                                "https://storage.googleapis.com/storage/v1",
                                "googlecloudstorage",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "github",
                                true,
                                "https://cdn.simpleicons.org/github",
                                Arrays.asList("github", "repo", "issues"),
                                Map.of("token", ""),
                                "GitHub REST API integration for repository and issue operations.",
                                "ApiToken",
                                "2022-11-28",
                                "https://api.github.com",
                                "github",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mixpanel",
                                true,
                                "https://cdn.simpleicons.org/mixpanel",
                                Arrays.asList("analytics", "mixpanel", "events"),
                                Map.of("project_token", ""),
                                "Mixpanel integration for event tracking and profile updates.",
                                "ApiKey",
                                "v2",
                                "https://api.mixpanel.com",
                                "mixpanel",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "cloudflare",
                                true,
                                "https://cdn.simpleicons.org/cloudflare",
                                Arrays.asList("cloudflare", "dns", "cdn"),
                                Map.of(
                                                "api_token", "",
                                                "zone_id", ""),
                                "Cloudflare integration for zones, cache purge, and DNS records.",
                                "ApiToken",
                                "v4",
                                "https://api.cloudflare.com/client/v4",
                                "cloudflare",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "hubspot",
                                true,
                                "https://cdn.simpleicons.org/hubspot",
                                Arrays.asList("crm", "hubspot"),
                                Map.of(
                                                "access_token", "",
                                                "token", ""),
                                "HubSpot CRM integration for contact operations.",
                                "OAuth2",
                                "v3",
                                "https://api.hubapi.com",
                                "hubspot",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "intercom",
                                true,
                                "https://cdn.simpleicons.org/intercom",
                                Arrays.asList("crm", "support", "intercom"),
                                Map.of(
                                                "access_token", "",
                                                "token", ""),
                                "Intercom integration for contact operations.",
                                "OAuth2",
                                "v2.11",
                                "https://api.intercom.io",
                                "intercom",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "shopify",
                                true,
                                "https://cdn.simpleicons.org/shopify",
                                Arrays.asList("ecommerce", "shopify"),
                                Map.of(
                                                "shop_domain", "",
                                                "access_token", "",
                                                "api_version", "2025-01"),
                                "Shopify Admin API integration for products.",
                                "ApiToken",
                                "2025-01",
                                "https://{shop}.myshopify.com/admin/api",
                                "shopify",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "microsoftgraph",
                                true,
                                "https://cdn.simpleicons.org/microsoft",
                                Arrays.asList("microsoft", "graph", "mail"),
                                Map.of(
                                                "access_token", "",
                                                "token", ""),
                                "Microsoft Graph integration for profile and mail operations.",
                                "OAuth2",
                                "v1.0",
                                "https://graph.microsoft.com/v1.0",
                                "microsoftgraph",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "googleworkspace",
                                true,
                                "https://cdn.simpleicons.org/googleworkspace",
                                Arrays.asList("google", "workspace", "admin"),
                                Map.of(
                                                "access_token", "",
                                                "token", ""),
                                "Google Workspace Admin SDK integration for user operations.",
                                "OAuth2",
                                "v1",
                                "https://admin.googleapis.com/admin/directory/v1",
                                "googleworkspace",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "oraclecloud",
                                true,
                                "https://cdn.simpleicons.org/oracle",
                                Arrays.asList("oracle", "cloud", "object-storage"),
                                Map.of(
                                                "base_url", "",
                                                "token", "",
                                                "namespace", ""),
                                "Oracle Cloud Object Storage integration.",
                                "BearerToken",
                                "v1",
                                "https://objectstorage.<region>.oraclecloud.com",
                                "oraclecloud",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "servicenow",
                                true,
                                "https://cdn.simpleicons.org/servicenow",
                                Arrays.asList("itsm", "servicenow"),
                                Map.of(
                                                "instance_url", "",
                                                "username", "",
                                                "password", ""),
                                "ServiceNow table API integration.",
                                "BasicAuth",
                                "v1",
                                "https://{instance}.service-now.com/api/now",
                                "servicenow",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "snowflake",
                                true,
                                "https://cdn.simpleicons.org/snowflake",
                                Arrays.asList("data", "warehouse", "snowflake"),
                                Map.of(
                                                "account_identifier", "",
                                                "token", "",
                                                "warehouse", "",
                                                "database", "",
                                                "schema", ""),
                                "Snowflake SQL API integration for query execution.",
                                "BearerToken",
                                "v2",
                                "https://{account}.snowflakecomputing.com/api/v2",
                                "snowflake",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "zendesk",
                                true,
                                "https://cdn.simpleicons.org/zendesk",
                                Arrays.asList("support", "zendesk", "tickets"),
                                Map.of(
                                                "subdomain", "",
                                                "email", "",
                                                "api_token", ""),
                                "Zendesk support ticket integration.",
                                "ApiToken",
                                "v2",
                                "https://{subdomain}.zendesk.com/api/v2",
                                "zendesk",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "salesforce",
                                true,
                                "https://imgs.search.brave.com/lwSbzlaufrR8gsJ0k6g1jJ9h9DHq_1RY5zNa7lxCxxA/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9jZG4t/aWNvbnMtcG5nLmZs/YXRpY29uLmNvbS81/MTIvNTk2OC81OTY4/OTE0LnBuZw",
                                Arrays.asList("crm", "salesforce"),
                                Map.of(
                                                "access_token", "",
                                                "instance_url", "",
                                                "api_version", "v61.0"),
                                "Salesforce REST API integration for SOQL and record operations.",
                                "OAuth2",
                                "v61.0",
                                "https://{instance}.my.salesforce.com/services/data",
                                "salesforce",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "cloudflare",
                                true,
                                "https://cdn.simpleicons.org/cloudflare",
                                Arrays.asList("cloudflare", "dns", "cdn"),
                                Map.of(
                                                "api_token", "",
                                                "zone_id", ""),
                                "Cloudflare integration for zones, cache purge, and DNS records.",
                                "ApiToken",
                                "v4",
                                "https://api.cloudflare.com/client/v4",
                                "cloudflare",
                                "",
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "jira",
                                true,
                                "https://upload.wikimedia.org/wikipedia/commons/8/8b/Atlassian_logo.svg",
                                Arrays.asList("project-management", "atlassian"),
                                Map.of(
                                                "scopes", "read:jira-work write:jira-work offline_access",
                                                "base_url", "",
                                                "email", "",
                                                "accessToken", ""),
                                "Jira integration for project issue tracking, boards, and workflow automation.",
                                "OAuth2",
                                "v3",
                                "https://api.atlassian.com/ex/jira/",
                                "jira",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "discord",
                                true,
                                "https://imgs.search.brave.com/aMHPYUn04oIOD4-afSNE8x_Tij9lX0OQeXmmSg9tYU0/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9zdGF0/aWMudmVjdGVlenku/Y29tL3N5c3RlbS9y/ZXNvdXJjZXMvdGh1/bWJuYWlscy8wMTgv/OTMwLzYwNC9zbWFs/bC9kaXNjb3JkLWxv/Z28tZGlzY29yZC1p/Y29uLXRyYW5zcGFy/ZW50LWZyZWUtcG5n/LnBuZw",
                                Arrays.asList("group dms, embedded messages", "update role"),
                                Map.of(
                                                "token", ""),
                                "Discord Integration",
                                "tokens",
                                "v1",
                                "https://discord.com",
                                "discord",
                                null,
                                null,
                                null));

                // 🔥 OAUTH_REQUIRED
                // integrations.add(new SystemIntegrations(
                // null,
                // "slack",
                // true,
                // "https://cdn.simpleicons.org/slack",
                // Arrays.asList("messaging", "channels"),
                // Map.of("bot_token", ""),
                // "Slack integration for posting messages and listing channels.",
                // "BearerToken",
                // "v1",
                // "https://slack.com/api",
                // "slack",
                // null,
                // null,
                // null));

                // 🟡 OAUTH_RECOMMENDED (Commented until OAuth implemented)
                // integrations.add(new SystemIntegrations(
                // null,
                // "notion",
                // true,
                // "https://cdn.simpleicons.org/notion",
                // Arrays.asList("knowledge-base", "docs"),
                // Map.of("api_key", ""),
                // "Notion integration for page creation and search.",
                // "ApiKey",
                // "v1",
                // "https://api.notion.com/v1",
                // "notion",
                // null,
                // null,
                // null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "airtable",
                                true,
                                "https://cdn.simpleicons.org/airtable",
                                Arrays.asList("database", "records"),
                                Map.of("api_key", ""),
                                "Airtable integration for listing and creating records.",
                                "ApiKey",
                                "v0",
                                "https://api.airtable.com/v0",
                                "airtable",
                                null,
                                null,
                                null));

                // 🔥 OAUTH_REQUIRED
                // integrations.add(new SystemIntegrations(
                // null,
                // "asana",
                // true,
                // "https://cdn.simpleicons.org/asana",
                // Arrays.asList("project-management", "tasks"),
                // Map.of("access_token", ""),
                // "Asana integration for project and task operations.",
                // "BearerToken",
                // "v1.0",
                // "https://app.asana.com/api/1.0",
                // "asana",
                // null,
                // null,
                // null));

                // 🟡 OAUTH_RECOMMENDED
                // integrations.add(new SystemIntegrations(
                // null,
                // "linear",
                // true,
                // "https://cdn.simpleicons.org/linear",
                // Arrays.asList("issue-tracking", "agile"),
                // Map.of("api_key", ""),
                // "Linear integration for team listing and issue creation.",
                // "ApiKey",
                // "v1",
                // "https://api.linear.app/graphql",
                // "linear",
                // null,
                // null,
                // null));

                // 🔥 OAUTH_REQUIRED (OAuth 1.0)
                // integrations.add(new SystemIntegrations(
                // null,
                // "trello",
                // true,
                // "https://cdn.simpleicons.org/trello",
                // Arrays.asList("boards", "cards"),
                // Map.of("key", "", "token", ""),
                // "Trello integration for board and card management.",
                // "ApiKey+Token",
                // "v1",
                // "https://api.trello.com/1",
                // "trello",
                // null,
                // null,
                // null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "clickup",
                                true,
                                "https://cdn.simpleicons.org/clickup",
                                Arrays.asList("tasks", "project-management"),
                                Map.of("api_token", ""),
                                "ClickUp integration for listing and creating tasks.",
                                "ApiToken",
                                "v2",
                                "https://api.clickup.com/api/v2",
                                "clickup",
                                null,
                                null,
                                null));

                // 🟡 OAUTH_RECOMMENDED
                // integrations.add(new SystemIntegrations(
                // null,
                // "monday",
                // true,
                // "https://www.google.com/s2/favicons?domain=monday.com&sz=256",
                // Arrays.asList("boards", "work-management"),
                // Map.of("api_key", ""),
                // "Monday.com integration for boards and items.",
                // "ApiKey",
                // "v2",
                // "https://api.monday.com/v2",
                // "monday",
                // null,
                // null,
                // null));

                // 🟡 OAUTH_RECOMMENDED
                // integrations.add(new SystemIntegrations(
                // null,
                // "freshdesk",
                // true,
                // "https://www.google.com/s2/favicons?domain=freshdesk.com&sz=256",
                // Arrays.asList("support", "tickets"),
                // Map.of("domain", "", "api_key", ""),
                // "Freshdesk integration for listing and creating tickets.",
                // "ApiKey",
                // "v2",
                // "https://{domain}.freshdesk.com/api/v2",
                // "freshdesk",
                // null,
                // null,
                // null));

                // 🟡 OAUTH_RECOMMENDED
                // integrations.add(new SystemIntegrations(
                // null,
                // "pipedrive",
                // true,
                // "https://www.google.com/s2/favicons?domain=pipedrive.com&sz=256",
                // Arrays.asList("crm", "sales"),
                // Map.of("domain", "", "api_token", ""),
                // "Pipedrive CRM integration for contacts and deals.",
                // "ApiToken",
                // "v1",
                // "https://{domain}.pipedrive.com/api/v1",
                // "pipedrive",
                // null,
                // null,
                // null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "brevo",
                                true,
                                "https://cdn.simpleicons.org/brevo",
                                Arrays.asList("email", "marketing"),
                                Map.of("api_key", ""),
                                "Brevo integration for sending email and contact management.",
                                "ApiKey",
                                "v3",
                                "https://api.brevo.com/v3",
                                "brevo",
                                null,
                                null,
                                null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "resend",
                                true,
                                "https://cdn.simpleicons.org/resend",
                                Arrays.asList("email", "transactional"),
                                Map.of("api_key", ""),
                                "Resend integration for transactional email and audience contacts.",
                                "ApiKey",
                                "v1",
                                "https://api.resend.com",
                                "resend",
                                null,
                                null,
                                null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "hunter",
                                true,
                                "https://www.google.com/s2/favicons?domain=hunter.io&sz=256",
                                Arrays.asList("lead-gen", "enrichment"),
                                Map.of("api_key", ""),
                                "Hunter integration for domain search and email finder.",
                                "ApiKey",
                                "v2",
                                "https://api.hunter.io/v2",
                                "hunter",
                                null,
                                null,
                                null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "serpapi",
                                true,
                                "https://www.google.com/s2/favicons?domain=serpapi.com&sz=256",
                                Arrays.asList("search", "news"),
                                Map.of("api_key", ""),
                                "SerpApi integration for web and news search automation.",
                                "ApiKey",
                                "v1",
                                "https://serpapi.com",
                                "serpapi",
                                null,
                                null,
                                null));

                // 🔑 API_KEY_OK (Active)
                integrations.add(new SystemIntegrations(
                                null,
                                "algolia",
                                true,
                                "https://cdn.simpleicons.org/algolia",
                                Arrays.asList("search", "indexing"),
                                Map.of("app_id", "", "api_key", ""),
                                "Algolia integration for indexing and searching records.",
                                "AppId+ApiKey",
                                "v1",
                                "https://{appId}-dsn.algolia.net",
                                "algolia",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "postmark",
                                true,
                                "https://www.google.com/s2/favicons?domain=postmarkapp.com&sz=256",
                                Arrays.asList("email", "transactional"),
                                Map.of("server_token", ""),
                                "Postmark integration for sending and listing outbound emails.",
                                "ApiToken",
                                "v1",
                                "https://api.postmarkapp.com",
                                "postmark",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mailjet",
                                true,
                                "https://www.google.com/s2/favicons?domain=mailjet.com&sz=256",
                                Arrays.asList("email", "contacts"),
                                Map.of("api_key", "", "api_secret", ""),
                                "Mailjet integration for email send and contact operations.",
                                "ApiKey+Secret",
                                "v3.1",
                                "https://api.mailjet.com",
                                "mailjet",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "plivo",
                                true,
                                "https://www.google.com/s2/favicons?domain=plivo.com&sz=256",
                                Arrays.asList("sms", "messaging"),
                                Map.of("auth_id", "", "auth_token", ""),
                                "Plivo integration for SMS send and message listing.",
                                "AuthId+AuthToken",
                                "v1",
                                "https://api.plivo.com/v1",
                                "plivo",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "razorpay",
                                true,
                                "https://cdn.simpleicons.org/razorpay",
                                Arrays.asList("payments", "billing"),
                                Map.of("key_id", "", "key_secret", ""),
                                "Razorpay integration for payment links and payment listing.",
                                "KeyId+KeySecret",
                                "v1",
                                "https://api.razorpay.com/v1",
                                "razorpay",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "stripe",
                                true,
                                "https://cdn.simpleicons.org/stripe",
                                Arrays.asList("payments", "customers"),
                                Map.of("api_key", ""),
                                "Stripe integration for payment links and customer listing.",
                                "ApiKey",
                                "v1",
                                "https://api.stripe.com/v1",
                                "stripe",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "cohere",
                                true,
                                "https://www.google.com/s2/favicons?domain=cohere.com&sz=256",
                                Arrays.asList("llm", "embeddings"),
                                Map.of("api_key", ""),
                                "Cohere integration for text generation and embeddings.",
                                "ApiKey",
                                "v1",
                                "https://api.cohere.com/v1",
                                "cohere",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "replicate",
                                true,
                                "https://cdn.simpleicons.org/replicate",
                                Arrays.asList("ai", "inference"),
                                Map.of("api_token", ""),
                                "Replicate integration for model prediction workflows.",
                                "ApiToken",
                                "v1",
                                "https://api.replicate.com/v1",
                                "replicate",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "assemblyai",
                                true,
                                "https://www.google.com/s2/favicons?domain=assemblyai.com&sz=256",
                                Arrays.asList("speech-to-text", "audio"),
                                Map.of("api_key", ""),
                                "AssemblyAI integration for transcription jobs.",
                                "ApiKey",
                                "v2",
                                "https://api.assemblyai.com/v2",
                                "assemblyai",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "deepgram",
                                true,
                                "https://cdn.simpleicons.org/deepgram",
                                Arrays.asList("speech", "transcription"),
                                Map.of("api_key", ""),
                                "Deepgram integration for speech intelligence workflows.",
                                "ApiKey",
                                "v1",
                                "https://api.deepgram.com/v1",
                                "deepgram",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "plausible",
                                true,
                                "https://cdn.simpleicons.org/plausibleanalytics",
                                Arrays.asList("analytics", "web"),
                                Map.of("api_key", "", "base_url", ""),
                                "Plausible integration for analytics queries and goals.",
                                "ApiKey",
                                "v2",
                                "https://plausible.io",
                                "plausible",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "amplitude",
                                true,
                                "https://www.google.com/s2/favicons?domain=amplitude.com&sz=256",
                                Arrays.asList("analytics", "events"),
                                Map.of("api_key", ""),
                                "Amplitude integration for tracking and identify events.",
                                "ApiKey",
                                "v2",
                                "https://api2.amplitude.com",
                                "amplitude",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "clearbit",
                                true,
                                "https://www.google.com/s2/favicons?domain=clearbit.com&sz=256",
                                Arrays.asList("enrichment", "contacts"),
                                Map.of("api_key", ""),
                                "Clearbit integration for person and company enrichment.",
                                "ApiKey",
                                "v2",
                                "https://person.clearbit.com",
                                "clearbit",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "abstractapi",
                                true,
                                "https://cdn.simpleicons.org/abstract",
                                Arrays.asList("validation", "enrichment"),
                                Map.of("api_key", ""),
                                "AbstractAPI integration for email validation and IP geolocation.",
                                "ApiKey",
                                "v1",
                                "https://abstractapi.com",
                                "abstractapi",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "ipinfo",
                                true,
                                "https://www.google.com/s2/favicons?domain=ipinfo.io&sz=256",
                                Arrays.asList("ip", "geo"),
                                Map.of("token", ""),
                                "ipinfo integration for IP intelligence lookups.",
                                "Token",
                                "v1",
                                "https://ipinfo.io",
                                "ipinfo",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "digitalocean",
                                true,
                                "https://cdn.simpleicons.org/digitalocean",
                                Arrays.asList("infrastructure", "cloud"),
                                Map.of("api_token", ""),
                                "DigitalOcean integration for droplet operations.",
                                "ApiToken",
                                "v2",
                                "https://api.digitalocean.com/v2",
                                "digitalocean",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "vercel",
                                true,
                                "https://cdn.simpleicons.org/vercel",
                                Arrays.asList("deployment", "hosting"),
                                Map.of("api_token", ""),
                                "Vercel integration for project operations.",
                                "ApiToken",
                                "v10",
                                "https://api.vercel.com",
                                "vercel",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "railway",
                                true,
                                "https://cdn.simpleicons.org/railway",
                                Arrays.asList("deployment", "infrastructure"),
                                Map.of("api_token", ""),
                                "Railway integration for project and environment listing.",
                                "ApiToken",
                                "v2",
                                "https://backboard.railway.com/graphql/v2",
                                "railway",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "supabase",
                                true,
                                "https://cdn.simpleicons.org/supabase",
                                Arrays.asList("database", "backend"),
                                Map.of("api_key", ""),
                                "Supabase integration for project management queries.",
                                "ApiKey",
                                "v1",
                                "https://api.supabase.com/v1",
                                "supabase",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "convertkit",
                                true,
                                "https://cdn.simpleicons.org/kit",
                                Arrays.asList("email-marketing", "subscribers"),
                                Map.of("api_key", "", "api_secret", ""),
                                "ConvertKit integration for forms and subscribers.",
                                "ApiKey",
                                "v3",
                                "https://api.convertkit.com/v3",
                                "convertkit",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(
                                null,
                                "mailerlite",
                                true,
                                "https://www.google.com/s2/favicons?domain=mailerlite.com&sz=256",
                                Arrays.asList("email-marketing", "subscribers"),
                                Map.of("api_key", ""),
                                "MailerLite integration for subscriber and group operations.",
                                "ApiKey",
                                "v2",
                                "https://api.mailerlite.com/api/v2",
                                "mailerlite",
                                null,
                                null,
                                null));

                integrations.add(new SystemIntegrations(null, "redis", true,
                                "https://www.google.com/s2/favicons?domain=redis.io&sz=256",
                                Arrays.asList("database", "cache"), Map.of("host", "", "port", "", "password", ""),
                                "Redis integration for API requests.", "ApiKey", null, null, "redis", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "mongodb", true,
                                "https://www.google.com/s2/favicons?domain=mongodb.com&sz=256",
                                Arrays.asList("database"), Map.of("connection_uri", ""),
                                "MongoDB integration for API requests.", "ApiKey", null, null, "mongodb", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "influxdb", true,
                                "https://www.google.com/s2/favicons?domain=influxdata.com&sz=256",
                                Arrays.asList("database", "time-series"),
                                Map.of("base_url", "", "token", "", "org", "", "bucket", ""),
                                "InfluxDB integration for API requests.", "ApiKey", null, null, "influxdb", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "elasticsearch", true,
                                "https://www.google.com/s2/favicons?domain=elastic.co&sz=256",
                                Arrays.asList("search", "database"), Map.of("base_url", "", "api_key", ""),
                                "Elasticsearch integration for API requests.", "ApiKey", null, null, "elasticsearch",
                                null, null, null));

                integrations.add(new SystemIntegrations(null, "meilisearch", true,
                                "https://www.google.com/s2/favicons?domain=meilisearch.com&sz=256",
                                Arrays.asList("search"), Map.of("base_url", "", "api_key", ""),
                                "Meilisearch integration for API requests.", "ApiKey", null, null, "meilisearch", null,
                                null, null));

                integrations.add(new SystemIntegrations(null, "qdrant", true,
                                "https://www.google.com/s2/favicons?domain=qdrant.tech&sz=256",
                                Arrays.asList("vector-db", "search"), Map.of("base_url", "", "api_key", ""),
                                "Qdrant integration for API requests.", "ApiKey", null, null, "qdrant", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "weaviate", true,
                                "https://www.google.com/s2/favicons?domain=weaviate.io&sz=256",
                                Arrays.asList("vector-db", "search"), Map.of("base_url", "", "api_key", ""),
                                "Weaviate integration for API requests.", "ApiKey", null, null, "weaviate", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "pinecone", true,
                                "https://www.google.com/s2/favicons?domain=pinecone.io&sz=256",
                                Arrays.asList("vector-db", "search"), Map.of("api_key", "", "environment", ""),
                                "Pinecone integration for API requests.", "ApiKey", null, null, "pinecone", null, null,
                                null));

                integrations.add(new SystemIntegrations(null, "mistralai", true,
                                "https://www.google.com/s2/favicons?domain=mistral.ai&sz=256",
                                Arrays.asList("ai", "llm"), Map.of("api_key", ""),
                                "Mistral AI integration for API requests.", "ApiKey", null, "https://api.mistral.ai/v1",
                                "mistralai", null, null, null));

                integrations.add(new SystemIntegrations(null, "togetherai", true,
                                "https://www.google.com/s2/favicons?domain=together.ai&sz=256",
                                Arrays.asList("ai", "llm"), Map.of("api_key", ""),
                                "Together AI integration for API requests.", "ApiKey", null,
                                "https://api.together.xyz/v1", "togetherai", null, null, null));

                integrations.add(new SystemIntegrations(null, "stabilityai", true,
                                "https://www.google.com/s2/favicons?domain=stability.ai&sz=256",
                                Arrays.asList("ai", "image"), Map.of("api_key", ""),
                                "Stability AI integration for API requests.", "ApiKey", null,
                                "https://api.stability.ai", "stabilityai", null, null, null));

                integrations.add(new SystemIntegrations(null, "elasticemail", true,
                                "https://www.google.com/s2/favicons?domain=elasticemail.com&sz=256",
                                Arrays.asList("email", "transactional"), Map.of("api_key", ""),
                                "Elastic Email integration for API requests.", "ApiKey", null,
                                "https://api.elasticemail.com/v4", "elasticemail", null, null, null));

                integrations.add(new SystemIntegrations(null, "smtp2go", true,
                                "https://www.google.com/s2/favicons?domain=smtp2go.com&sz=256",
                                Arrays.asList("email", "transactional"), Map.of("api_key", ""),
                                "SMTP2GO integration for API requests.", "ApiKey", null, "https://api.smtp2go.com/v3",
                                "smtp2go", null, null, null));

                integrations.add(new SystemIntegrations(null, "messagebird", true,
                                "https://www.google.com/s2/favicons?domain=messagebird.com&sz=256",
                                Arrays.asList("messaging", "sms"), Map.of("api_key", ""),
                                "MessageBird integration for API requests.", "ApiKey", null,
                                "https://rest.messagebird.com", "messagebird", null, null, null));

                integrations.add(new SystemIntegrations(null, "sentry", true,
                                "https://www.google.com/s2/favicons?domain=sentry.io&sz=256",
                                Arrays.asList("monitoring", "errors"), Map.of("dsn", ""),
                                "Sentry integration for API requests.", "ApiKey", null, null, "sentry", null, null,
                                null));

                for (SystemIntegrations integration : integrations) {
                        systemIntegrationsRepository.save(integration);
                }
                System.out.println(">>> SystemIntegrations SEEDING DONE <<<");

                System.out.println(">>> Removing Duplicates Now <<<");
                removeDuplicate();
                System.out.println(">>> Duplicates Removed <<<");
                System.exit(0);
        }

        public void removeDuplicate() {
                systemIntegrationsRepository.deleteDuplicateProviders();
        }

        private void seedDraftWorkflows() {
                System.out.println(">>> RUNNING workflow SEEDER <<<");
        }

        private void seedAll() {
                seedSystemIntegrations();
                seedDraftWorkflows();
        }
}
