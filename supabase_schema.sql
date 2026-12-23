-- =====================================================================
-- SumerGram (سومرگرام) — Complete Supabase PostgreSQL Schema
-- الصق هذا الملف بالكامل في Supabase SQL Editor واضغط Run
-- =====================================================================

create extension if not exists pgcrypto;

-- 1. جدول المستخدمين والملفات الشخصية والبوتات
create table if not exists public.sg_users (
  id text primary key,
  name text not null,
  username text unique not null,
  bio text default '',
  birthday text,
  avatar_url text,
  avatar_gradient text default 'sky',
  badge text default 'none',
  role text default 'user',
  is_banned boolean default false,
  is_online boolean default false,
  last_seen timestamptz default now(),
  stars_balance integer default 100,
  is_premium boolean default false,
  is_bot boolean default false,
  bot_kind text,
  bot_owner_id text,
  bot_description text,
  bot_disabled boolean default false,
  bot_commands jsonb default '[]'::jsonb,
  bot_buttons jsonb default '[]'::jsonb,
  bot_auto_replies jsonb default '[]'::jsonb,
  profile_music jsonb,
  gifts jsonb default '[]'::jsonb,
  wearable_gift_icon_key text,
  wearable_gift_title text,
  profile_header_accent text,
  created_at timestamptz default now()
);

-- جدول خاص وآمن لكلمات المرور المشفرة (bcrypt) — ممنوع القراءة المباشرة من العميل
create table if not exists public.sg_auth (
  user_id text primary key references public.sg_users(id) on delete cascade,
  username text unique not null,
  password_hash text not null,
  updated_at timestamptz default now()
);

-- جدول جلسات تسجيل الدخول
create table if not exists public.sg_sessions (
  token text primary key,
  user_id text not null references public.sg_users(id) on delete cascade,
  created_at timestamptz default now()
);

-- 2. جدول جهات الاتصال والأسماء المستعارة
create table if not exists public.sg_contacts (
  owner_id text not null references public.sg_users(id) on delete cascade,
  contact_user_id text not null references public.sg_users(id) on delete cascade,
  alias text default '',
  created_at timestamptz default now(),
  primary key (owner_id, contact_user_id)
);

-- 3. جدول المحادثات والمجموعات والقنوات
create table if not exists public.sg_chats (
  id text primary key,
  type text not null,
  title text not null,
  username text,
  description text,
  avatar_url text,
  avatar_gradient text default 'sky',
  badge text default 'none',
  member_ids text[] default '{}',
  admin_ids text[] default '{}',
  admin_permissions jsonb default '{}'::jsonb,
  owner_id text not null,
  is_pinned boolean default false,
  is_muted boolean default false,
  is_favorite boolean default false,
  is_archived boolean default false,
  is_private_channel boolean default false,
  invite_code text,
  pinned_message_id text,
  last_message_text text,
  last_message_at timestamptz default now(),
  last_message_sender_id text,
  unread_count integer default 0,
  stars_balance integer default 0,
  welcome_message text,
  welcome_enabled boolean default false,
  allow_comments boolean default false,
  sign_messages boolean default false,
  reactions_enabled boolean default true,
  allowed_reactions text[] default array['❤️','👍','🔥','👏','😂','😮'],
  removed_user_ids text[] default '{}',
  theme_accent text,
  boost_count integer default 0,
  boost_level integer default 0,
  gifts jsonb default '[]'::jsonb,
  created_at timestamptz default now()
);

-- 4. جدول الرسائل
create table if not exists public.sg_messages (
  id text primary key,
  chat_id text not null references public.sg_chats(id) on delete cascade,
  sender_id text not null,
  sender_name text not null,
  sender_badge text default 'none',
  kind text default 'text',
  text text default '',
  media_url text,
  file_name text,
  file_size bigint,
  audio_title text,
  audio_artist text,
  latitude double precision,
  longitude double precision,
  sticker_id text,
  sticker_emoji text,
  sticker_label text,
  sticker_pack_name text,
  voice_duration integer,
  reply_to_id text,
  reply_to_sender text,
  reply_to_text text,
  forwarded_from text,
  inline_buttons jsonb default '[]'::jsonb,
  poll jsonb,
  gift_card jsonb,
  reactions jsonb default '[]'::jsonb,
  read_by text[] default '{}',
  views_count integer default 1,
  delivery_status text default 'read',
  is_edited boolean default false,
  is_deleted boolean default false,
  created_at timestamptz default now()
);

create index if not exists idx_sg_messages_chat_created
  on public.sg_messages (chat_id, created_at asc);

-- 5. جدول القصص (Stories)
create table if not exists public.sg_stories (
  id text primary key,
  user_id text not null,
  user_name text not null,
  user_badge text default 'none',
  avatar_url text,
  avatar_gradient text default 'sky',
  text text default '',
  caption text,
  media_type text default 'text',
  bg_gradient text default 'sky',
  image_url text,
  viewer_ids text[] default '{}',
  reactions jsonb default '[]'::jsonb,
  is_pinned boolean default false,
  is_archived boolean default false,
  created_at timestamptz default now(),
  expires_at timestamptz default (now() + interval '24 hours')
);

-- 6. جدول المجلدات المخصصة للمستخدمين
create table if not exists public.sg_folders (
  id text primary key,
  owner_id text not null,
  name text not null,
  chat_ids text[] default '{}',
  include_types text[] default '{}',
  only_unread boolean default false,
  created_at timestamptz default now()
);

-- 7. جدول الملصقات
create table if not exists public.sg_stickers (
  id text primary key,
  pack_id text not null,
  pack_name text not null,
  emoji text not null,
  label text not null,
  image_url text,
  bg_color_hex text default '#007AFF',
  created_at timestamptz default now()
);

-- 8. جدول البلاغات
create table if not exists public.sg_reports (
  id text primary key,
  reporter_id text not null,
  reporter_name text not null,
  target_type text not null,
  target_id text not null,
  reason text not null,
  status text default 'open',
  created_at timestamptz default now()
);

-- 9. جدول الهدايا المخصصة وسوق الهدايا
create table if not exists public.custom_gifts (
  id text primary key,
  icon_key text default 'crown',
  emoji text default '🎁',
  title text not null,
  title_en text default '',
  description text default '',
  stars_cost integer default 50,
  rarity text default 'normal',
  accent_hex text default '#F59E0B',
  serial_prefix text default 'SG',
  supply_label text,
  custom_image_url text,
  custom_emoji text,
  stock_limit integer,
  stock_sold integer default 0,
  is_custom boolean default true,
  created_at timestamptz default now()
);

create table if not exists public.gift_market_listings (
  id text primary key,
  gift_data jsonb not null,
  seller_id text not null,
  seller_name text default '',
  seller_handle text default '',
  currency text default 'stars',
  price_stars integer default 0,
  price_ton numeric default 0,
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint
);

-- 10. جدول طلبات TON والدعم الفني والإعدادات العامة وسجلات القنوات
create table if not exists public.sg_ton_orders (
  id text primary key,
  user_id text not null,
  user_name text not null,
  user_handle text not null,
  type text not null,
  package_id text not null,
  package_label text not null,
  ton_amount numeric not null,
  stars_amount integer,
  premium_months integer,
  memo text not null,
  tx_hash_or_note text not null,
  status text default 'pending',
  created_at bigint not null default (extract(epoch from now()) * 1000)::bigint,
  resolved_at bigint
);

create table if not exists public.sg_support_inbox (
  id text primary key,
  user_id text not null,
  user_name text not null,
  user_username text not null,
  chat_id text not null,
  text text not null,
  from_owner boolean default false,
  created_at timestamptz default now()
);

create table if not exists public.sg_channel_logs (
  id text primary key,
  chat_id text not null references public.sg_chats(id) on delete cascade,
  actor_id text not null,
  actor_name text not null,
  action text not null,
  summary text not null,
  created_at timestamptz default now()
);

create table if not exists public.sg_app_settings (
  id text primary key default 'global',
  allow_registration boolean default true,
  welcome_notice text default 'أهلاً بك في سومرگرام — تواصل فوري بتصميم زجاجي فاخر.',
  app_name text default 'سومرگرام',
  maintenance_mode boolean default false,
  ton_wallet text default 'UQAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAJKZ'
);

-- =====================================================================
-- Row Level Security (RLS)
-- =====================================================================
alter table public.sg_auth enable row level security;
alter table public.sg_sessions enable row level security;
alter table public.sg_users enable row level security;
alter table public.sg_contacts enable row level security;
alter table public.sg_chats enable row level security;
alter table public.sg_messages enable row level security;
alter table public.sg_stories enable row level security;
alter table public.sg_folders enable row level security;
alter table public.sg_stickers enable row level security;
alter table public.sg_reports enable row level security;
alter table public.custom_gifts enable row level security;
alter table public.gift_market_listings enable row level security;
alter table public.sg_ton_orders enable row level security;
alter table public.sg_support_inbox enable row level security;
alter table public.sg_channel_logs enable row level security;
alter table public.sg_app_settings enable row level security;

-- منح الصلاحيات الكاملة لجدول المخطط public لحل أخطاء permission denied نهائياً
grant usage on schema public to anon, authenticated;
grant all privileges on table
  public.sg_users,
  public.sg_contacts,
  public.sg_chats,
  public.sg_messages,
  public.sg_stories,
  public.sg_folders,
  public.sg_stickers,
  public.sg_reports,
  public.custom_gifts,
  public.gift_market_listings,
  public.sg_ton_orders,
  public.sg_support_inbox,
  public.sg_channel_logs,
  public.sg_app_settings
to anon, authenticated;
grant all privileges on all sequences in schema public to anon, authenticated;
revoke all on table public.sg_auth from anon, authenticated;
revoke all on table public.sg_sessions from anon, authenticated;

-- NOTE: sg_auth و sg_sessions ليس لهما أي سياسات مباشرة (مغلقان تماماً، الوصول فقط عبر RPC)

do $$
declare
  t text;
  tables text[] := array[
    'sg_users','sg_contacts','sg_chats','sg_messages','sg_stories',
    'sg_folders','sg_stickers','sg_reports','custom_gifts',
    'gift_market_listings','sg_ton_orders','sg_support_inbox',
    'sg_channel_logs','sg_app_settings'
  ];
begin
  foreach t in array tables loop
    execute format('drop policy if exists "sg_public_all" on public.%I;', t);
    execute format('create policy "sg_public_all" on public.%I for all to anon, authenticated using (true) with check (true);', t);
  end loop;
end $$;

-- =====================================================================
-- دوال المصادقة الآمنة (bcrypt على السيرفر بدون كشف كلمات المرور)
-- =====================================================================
create or replace function public.sg_register(
  p_name text,
  p_username text,
  p_password text
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_name text := trim(coalesce(p_name, ''));
  v_username text := lower(ltrim(trim(coalesce(p_username, '')), '@'));
  v_user_id text;
  v_is_dev boolean;
  v_human_count integer;
  v_token text;
  v_user public.sg_users;
begin
  if char_length(v_name) < 2 then
    return jsonb_build_object('error', 'يرجى إدخال اسم واضح (حرفان على الأقل)');
  end if;
  if v_username !~ '^[a-z][a-z0-9_]{2,24}$' then
    return jsonb_build_object('error', 'اسم المستخدم يجب أن يبدأ بحرف إنجليزي (3 أحرف على الأقل، أحرف وأرقام و _ فقط)');
  end if;
  if char_length(coalesce(p_password, '')) < 4 then
    return jsonb_build_object('error', 'الرمز السري يجب أن يكون 4 أحرف على الأقل');
  end if;
  if exists (select 1 from public.sg_users where lower(username) = v_username)
     or exists (select 1 from public.sg_auth where lower(username) = v_username) then
    return jsonb_build_object('error', 'اسم المستخدم @' || v_username || ' مستخدم بالفعل');
  end if;

  select count(*) into v_human_count from public.sg_users where is_bot = false;
  v_is_dev := (v_username = 'bmw' or v_human_count = 0);
  v_user_id := 'usr-' || substr(replace(gen_random_uuid()::text, '-', ''), 1, 10);

  insert into public.sg_users (
    id, name, username, bio, avatar_gradient, badge, role,
    is_premium, stars_balance, is_online, last_seen, created_at
  ) values (
    v_user_id, v_name, v_username, 'مستخدم سومرگرام', 'sky',
    case when v_is_dev then 'developer' else 'none' end,
    case when v_is_dev then 'developer' else 'user' end,
    v_is_dev,
    case when v_is_dev then 1500 else 100 end,
    true, now(), now()
  ) returning * into v_user;

  insert into public.sg_auth (user_id, username, password_hash)
  values (v_user_id, v_username, crypt(p_password, gen_salt('bf')));

  -- إنشاء محادثة الرسائل المحفوظة تلقائياً
  insert into public.sg_chats (
    id, type, title, owner_id, member_ids, last_message_text, last_message_at, created_at
  ) values (
    'saved-' || v_user_id, 'saved', 'الرسائل المحفوظة', v_user_id, array[v_user_id],
    'احتفظ برسائلك وملاحظاتك هنا', now(), now()
  ) on conflict (id) do nothing;

  -- إضافة المستخدم للقناة الرسمية
  update public.sg_chats
  set member_ids = array_append(member_ids, v_user_id)
  where id = 'channel-sumergram-official' and not (v_user_id = any(member_ids));

  v_token := encode(gen_random_bytes(32), 'hex');
  insert into public.sg_sessions (token, user_id) values (v_token, v_user_id);

  return jsonb_build_object('token', v_token, 'user', to_jsonb(v_user));
end;
$$;

create or replace function public.sg_login(
  p_username text,
  p_password text
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_username text := lower(ltrim(trim(coalesce(p_username, '')), '@'));
  v_auth public.sg_auth;
  v_user public.sg_users;
  v_token text;
begin
  select * into v_auth from public.sg_auth where lower(username) = v_username;
  if not found then
    return jsonb_build_object('error', 'الحساب غير موجود. أنشئ حساباً جديداً أولاً.');
  end if;

  if v_auth.password_hash <> crypt(coalesce(p_password, ''), v_auth.password_hash) then
    return jsonb_build_object('error', 'الرمز السري غير صحيح');
  end if;

  select * into v_user from public.sg_users where id = v_auth.user_id;
  if not found then
    return jsonb_build_object('error', 'بيانات الحساب غير متوفرة');
  end if;
  if v_user.is_banned then
    return jsonb_build_object('error', 'تم تعليق هذا الحساب');
  end if;

  update public.sg_users set is_online = true, last_seen = now() where id = v_user.id returning * into v_user;

  v_token := encode(gen_random_bytes(32), 'hex');
  insert into public.sg_sessions (token, user_id) values (v_token, v_user.id);

  return jsonb_build_object('token', v_token, 'user', to_jsonb(v_user));
end;
$$;

create or replace function public.sg_get_session(p_token text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_user_id text;
  v_user public.sg_users;
begin
  select user_id into v_user_id from public.sg_sessions where token = p_token;
  if not found then
    return jsonb_build_object('error', 'session_expired');
  end if;
  select * into v_user from public.sg_users where id = v_user_id;
  if not found or v_user.is_banned then
    return jsonb_build_object('error', 'session_expired');
  end if;
  update public.sg_users set is_online = true, last_seen = now() where id = v_user.id returning * into v_user;
  return jsonb_build_object('user', to_jsonb(v_user));
end;
$$;

create or replace function public.sg_logout(p_token text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  delete from public.sg_sessions where token = p_token;
end;
$$;

-- تحديث اسم المستخدم في sg_auth أيضاً عند تعديل الملف الشخصي
create or replace function public.sg_sync_username(p_user_id text, p_username text)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
  update public.sg_auth
  set username = lower(ltrim(trim(p_username), '@')), updated_at = now()
  where user_id = p_user_id;
end;
$$;

-- =====================================================================
-- البيانات الأساسية (البوتات الرسمية + القناة الرسمية)
-- =====================================================================
insert into public.sg_app_settings (id) values ('global') on conflict (id) do nothing;

insert into public.sg_users (
  id, name, username, bio, avatar_url, avatar_gradient, badge, role, is_bot, bot_kind, bot_description
) values
  (
    'bot-botmaker', 'صانع البوتات', 'botmaker',
    'البوت الرسمي لإنشاء وإدارة بوتات سومرگرام.',
    'res://img_botmaker_avatar', 'indigo', 'gold', 'user', true, 'maker',
    'أنشئ بوتات التواصل، القنوات، الرد التلقائي، والاستطلاعات بسهولة.'
  ),
  (
    'bot-support', 'دعم سومرگرام', 'SumerSupport',
    'الدعم الفني الرسمي لتطبيق سومرگرام — نساعدك على مدار الساعة.',
    'res://img_official_channel', 'sky', 'gold', 'user', true, 'contact',
    'أرسل استفسارك أو بلاغك وسيصل مباشرة إلى فريق الإدارة.'
  ),
  (
    'bot-gifts', 'متجر الهدايا', 'SumerGiftsBot',
    'تصفح هدايا سومرگرام النادرة وتحقق من رصيد النجوم.',
    'res://img_mascot_hi', 'amber', 'gold', 'user', true, 'custom',
    'استعرض كتالوج الهدايا العراقية والمقتنيات النادرة.'
  )
on conflict (id) do nothing;

insert into public.sg_chats (
  id, type, title, username, description, avatar_url, avatar_gradient, badge,
  member_ids, owner_id, is_pinned, last_message_text, last_message_at, boost_count, boost_level
) values (
  'channel-sumergram-official', 'channel', 'سومرگرام الرسمية', 'sumergram',
  'القناة الرسمية لتطبيق سومرگرام — أخبار التحديثات، المزايا الجديدة، والملصقات.',
  'res://img_official_channel', 'sky', 'gold',
  array['bot-botmaker','bot-support','bot-gifts'], 'system', true,
  'أهلاً بكم في تطبيق سومرگرام المتصل أونلاين بـ Supabase!', now(), 14, 2
) on conflict (id) do nothing;

insert into public.sg_messages (
  id, chat_id, sender_id, sender_name, sender_badge, kind, media_url, text, views_count
) values (
  'msg-official-1', 'channel-sumergram-official', 'system', 'سومرگرام الرسمية', 'gold', 'image',
  'res://img_mascot_hi',
  E'أهلاً بكم في تطبيق سومرگرام الأصلي لأندرويد!\nالرسائل، القصص، جهات الاتصال، والملفات الشخصية متصلة الآن مباشرة بقاعدة بيانات Supabase.',
  1280
) on conflict (id) do nothing;

insert into public.sg_stories (
  id, user_id, user_name, user_badge, avatar_url, avatar_gradient, text, caption, media_type, bg_gradient
) values (
  'story-welcome-sumer', 'system', 'سومرگرام', 'gold', 'res://img_official_channel', 'sky',
  'مرحباً بك في سومرگرام! شارك قصصك اليومية، أرسل الهدايا العراقية، وأنشئ بوتاتك الخاصة.',
  'إصدار سومرگرام أونلاين ✨', 'text', 'sky'
) on conflict (id) do nothing;

-- =====================================================================
-- صلاحيات تنفيذ الدوال (RPC) + Storage Bucket للصور والفيديو والصوت
-- =====================================================================
grant execute on function public.sg_register(text, text, text) to anon, authenticated;
grant execute on function public.sg_login(text, text) to anon, authenticated;
grant execute on function public.sg_get_session(text) to anon, authenticated;
grant execute on function public.sg_logout(text) to anon, authenticated;
grant execute on function public.sg_sync_username(text, text) to anon, authenticated;

insert into storage.buckets (id, name, public)
values ('sumergram-media', 'sumergram-media', true)
on conflict (id) do nothing;

drop policy if exists "sg_media_public_read" on storage.objects;
create policy "sg_media_public_read" on storage.objects
  for select using (bucket_id = 'sumergram-media');

drop policy if exists "sg_media_public_upload" on storage.objects;
create policy "sg_media_public_upload" on storage.objects
  for insert with check (bucket_id = 'sumergram-media');

drop policy if exists "sg_media_public_update" on storage.objects;
create policy "sg_media_public_update" on storage.objects
  for update using (bucket_id = 'sumergram-media');

drop policy if exists "sg_media_public_delete" on storage.objects;
create policy "sg_media_public_delete" on storage.objects
  for delete using (bucket_id = 'sumergram-media');
