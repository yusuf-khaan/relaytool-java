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

                // integrations.add(new SystemIntegrations(
                // null,
                // "instagram",
                // true,
                // "https://upload.wikimedia.org/wikipedia/commons/e/e7/Instagram_logo_2016.svg",
                // Arrays.asList("social", "facebook-meta"),
                // Map.of(
                // "scopes", "basic,media",
                // "access_token", ""),
                // "Instagram API integration for post insights and publishing.",
                // "OAuth2",
                // "v1",
                // "https://graph.instagram.com/",
                // "instagram",
                // "https://yourdomain.com/api/integrations/instagram/callback",
                // null,
                // null));

                // integrations.add(new SystemIntegrations(
                // null,
                // "facebook",
                // true,
                // "https://upload.wikimedia.org/wikipedia/commons/e/e7/Instagram_logo_2016.svg",
                // Arrays.asList("social", "facebook-meta"),
                // Map.of(
                // "scopes", "basic,media",
                // "access_token", ""),
                // "Instagram API integration for post insights and publishing.",
                // "OAuth2",
                // "v1",
                // "https://graph.instagram.com/",
                // "instagram",
                // "https://yourdomain.com/api/integrations/instagram/callback",
                // null,
                // null));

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
                                "https://cdn.simpleicons.org/salesforce",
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

                for (SystemIntegrations integration : integrations) {
                        systemIntegrationsRepository.save(integration);
                }
                System.out.println(">>> SystemIntegrations SEEDING DONE <<<");
                System.exit(0);
        }

        private void seedDraftWorkflows() {
                System.out.println(">>> RUNNING workflow SEEDER <<<");
        }

        private void seedAll() {
                seedSystemIntegrations();
                seedDraftWorkflows();
        }
}
