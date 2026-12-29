import { useEffect, useMemo, useState } from 'react';
import {
  ArrowLeft,
  Bell,
  Clock,
  Edit3,
  FolderGit2,
  History,
  Home,
  Info,
  Library,
  Moon,
  MoreVertical,
  Play,
  PlaySquare,
  Search,
  Sun,
  Trash2,
  Tv,
  User,
  X,
} from 'lucide-react';
import {
  ALL_VIDEOS,
  CHANNELS,
  DEFAULT_SUBSCRIBED_CHANNEL_IDS,
  DEFAULT_USER,
  NOTIFICATIONS,
  SEED_COMMENTS,
  SHORTS,
  SUGGESTED_KEYWORDS,
  VIDEOS,
} from './data/sampleData';
import {
  CATEGORIES,
  Category,
  PersistedState,
  RouteName,
  Video,
} from './types';
import { formatSubscribers, formatViews, getInitials } from './utils/formatters';
import { VideoThumbnail } from './components/VideoThumbnail';
import { VideoDetailView } from './components/VideoDetailView';
import { ShortsView } from './components/ShortsView';
import {
  ConfirmDialog,
  EditProfileModal,
  NotificationsSheet,
  ProjectDocsModal,
  ShareModal,
  ToastBanner,
  VideoOptionsSheet,
} from './components/Overlays';

const STORAGE_KEY = 'youtube_custom_state_v1';

const INITIAL_STATE: PersistedState = {
  likedVideoIds: ['v01'],
  dislikedVideoIds: [],
  savedVideoIds: ['v02', 'v05'],
  favoriteVideoIds: ['v01', 'v06'],
  subscribedChannelIds: DEFAULT_SUBSCRIBED_CHANNEL_IDS,
  watchHistory: [
    { videoId: 'v01', watchedAt: Date.now() - 3600 * 1000 },
    { videoId: 'v02', watchedAt: Date.now() - 7200 * 1000 },
  ],
  searchHistory: [
    { id: 'sh_1', keyword: 'Jetpack Compose', createdAt: Date.now() - 10_000_000 },
    { id: 'sh_2', keyword: 'Nhạc Lofi Sài Gòn', createdAt: Date.now() - 20_000_000 },
  ],
  userComments: [],
  user: DEFAULT_USER,
  isDarkMode: false,
  notificationsEnabled: true,
};

function loadInitialState(): PersistedState {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) return INITIAL_STATE;
    const parsed = JSON.parse(raw) as Partial<PersistedState>;
    return {
      ...INITIAL_STATE,
      ...parsed,
      user: parsed.user?.name ? parsed.user : INITIAL_STATE.user,
    };
  } catch {
    return INITIAL_STATE;
  }
}

export default function App() {
  const [state, setState] = useState<PersistedState>(loadInitialState);
  const [route, setRoute] = useState<RouteName>('home');
  const [activeVideoId, setActiveVideoId] = useState<string>('v01');
  const [selectedCategory, setSelectedCategory] = useState<Category>('Tất cả');
  const [searchQuery, setSearchQuery] = useState('');
  const [searchCategory, setSearchCategory] = useState<Category>('Tất cả');
  const [shortsQuery, setShortsQuery] = useState('');

  // Overlays & toast
  const [menuVideo, setMenuVideo] = useState<Video | null>(null);
  const [shareVideo, setShareVideo] = useState<Video | null>(null);
  const [showNotifications, setShowNotifications] = useState(false);
  const [showEditProfile, setShowEditProfile] = useState(false);
  const [showAbout, setShowAbout] = useState(false);
  const [showClearHistoryConfirm, setShowClearHistoryConfirm] = useState(false);
  const [showProjectDocs, setShowProjectDocs] = useState(false);
  const [toast, setToast] = useState<string | null>(null);

  // Sync Tailwind v4 class-based dark mode
  useEffect(() => {
    document.documentElement.classList.toggle('dark', state.isDarkMode);
  }, [state.isDarkMode]);

  // Persist to localStorage
  useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Ignore storage quota errors
    }
  }, [state]);

  const showToast = (msg: string) => {
    setToast(msg);
  };

  useEffect(() => {
    if (!toast) return;
    const t = window.setTimeout(() => setToast(null), 2400);
    return () => window.clearTimeout(t);
  }, [toast]);

  const getChannel = (id: string) => CHANNELS.find((c) => c.id === id);
  const getVideo = (id: string) => ALL_VIDEOS.find((v) => v.id === id);
  const getComments = (videoId: string) =>
    [...state.userComments, ...SEED_COMMENTS].filter((c) => c.videoId === videoId);

  const openVideo = (videoId: string) => {
    setActiveVideoId(videoId);
    setRoute('detail');
    setState((prev) => ({
      ...prev,
      watchHistory: [
        { videoId, watchedAt: Date.now() },
        ...prev.watchHistory.filter((h) => h.videoId !== videoId),
      ].slice(0, 50),
    }));
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  const toggleLike = (videoId: string) => {
    const exists = state.likedVideoIds.includes(videoId);
    setState((prev) => ({
      ...prev,
      likedVideoIds: exists
        ? prev.likedVideoIds.filter((id) => id !== videoId)
        : [...prev.likedVideoIds, videoId],
      dislikedVideoIds: prev.dislikedVideoIds.filter((id) => id !== videoId),
    }));
    showToast(exists ? 'Đã bỏ thích video' : 'Đã thích video');
  };

  const toggleDislike = (videoId: string) => {
    const exists = state.dislikedVideoIds.includes(videoId);
    setState((prev) => ({
      ...prev,
      dislikedVideoIds: exists
        ? prev.dislikedVideoIds.filter((id) => id !== videoId)
        : [...prev.dislikedVideoIds, videoId],
      likedVideoIds: prev.likedVideoIds.filter((id) => id !== videoId),
    }));
    showToast(exists ? 'Đã hoàn tác' : 'Đã đánh dấu không thích');
  };

  const toggleSave = (videoId: string) => {
    const exists = state.savedVideoIds.includes(videoId);
    setState((prev) => ({
      ...prev,
      savedVideoIds: exists
        ? prev.savedVideoIds.filter((id) => id !== videoId)
        : [...prev.savedVideoIds, videoId],
    }));
    showToast(exists ? 'Đã xóa khỏi danh sách xem sau' : 'Đã lưu vào xem sau');
  };

  const toggleFavorite = (videoId: string) => {
    const exists = state.favoriteVideoIds.includes(videoId);
    setState((prev) => ({
      ...prev,
      favoriteVideoIds: exists
        ? prev.favoriteVideoIds.filter((id) => id !== videoId)
        : [...prev.favoriteVideoIds, videoId],
    }));
    showToast(exists ? 'Đã xóa khỏi yêu thích' : 'Đã thêm vào yêu thích');
  };

  const toggleSubscribe = (channelId: string) => {
    const ch = getChannel(channelId);
    const exists = state.subscribedChannelIds.includes(channelId);
    setState((prev) => ({
      ...prev,
      subscribedChannelIds: exists
        ? prev.subscribedChannelIds.filter((id) => id !== channelId)
        : [...prev.subscribedChannelIds, channelId],
    }));
    showToast(
      exists
        ? `Đã hủy đăng ký ${ch?.name ?? 'kênh'}`
        : `Đã đăng ký ${ch?.name ?? 'kênh'}`,
    );
  };

  const addComment = (videoId: string, text: string): boolean => {
    const clean = text.trim();
    if (!clean) {
      showToast('Vui lòng nhập nội dung bình luận');
      return false;
    }
    const newItem = {
      id: `uc_${Date.now()}`,
      videoId,
      username: state.user.name,
      content: clean,
      createdAt: 'Vừa xong',
      likes: 0,
    };
    setState((prev) => ({
      ...prev,
      userComments: [newItem, ...prev.userComments],
    }));
    showToast('Đã gửi bình luận');
    return true;
  };

  const commitSearch = (raw: string) => {
    const kw = raw.trim();
    if (!kw) return;
    setSearchQuery(kw);
    setState((prev) => ({
      ...prev,
      searchHistory: [
        { id: `sh_${Date.now()}`, keyword: kw, createdAt: Date.now() },
        ...prev.searchHistory.filter(
          (item) => item.keyword.toLowerCase() !== kw.toLowerCase(),
        ),
      ].slice(0, 15),
    }));
  };

  const homeVideos = useMemo(
    () =>
      selectedCategory === 'Tất cả'
        ? VIDEOS
        : VIDEOS.filter((v) => v.category === selectedCategory),
    [selectedCategory],
  );

  const searchResults = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    return ALL_VIDEOS.filter((v) => {
      const catOk = searchCategory === 'Tất cả' || v.category === searchCategory;
      if (!catOk) return false;
      if (!q) return true;
      const chName = getChannel(v.channelId)?.name.toLowerCase() ?? '';
      return (
        v.title.toLowerCase().includes(q) ||
        v.description.toLowerCase().includes(q) ||
        chName.includes(q) ||
        v.category.toLowerCase().includes(q)
      );
    });
  }, [searchQuery, searchCategory]);

  const filteredShorts = useMemo(() => {
    const q = shortsQuery.trim().toLowerCase();
    if (!q) return SHORTS;
    return SHORTS.filter((s) => {
      const chName = getChannel(s.channelId)?.name.toLowerCase() ?? '';
      return (
        s.title.toLowerCase().includes(q) ||
        chName.includes(q) ||
        s.category.toLowerCase().includes(q)
      );
    });
  }, [shortsQuery]);

  const subscribedChannels = useMemo(
    () => CHANNELS.filter((c) => state.subscribedChannelIds.includes(c.id)),
    [state.subscribedChannelIds],
  );

  const activeVideo = getVideo(activeVideoId) ?? VIDEOS[0];
  const recommendedVideos = useMemo(
    () =>
      VIDEOS.filter((v) => v.id !== activeVideo.id)
        .sort((a, b) =>
          (b.category === activeVideo.category ? 1 : 0) -
          (a.category === activeVideo.category ? 1 : 0),
        )
        .slice(0, 8),
    [activeVideo],
  );

  const effectiveSubscriberCount = (channelId: string) => {
    const ch = getChannel(channelId);
    if (!ch) return 0;
    const initSub = DEFAULT_SUBSCRIBED_CHANNEL_IDS.includes(channelId);
    const curSub = state.subscribedChannelIds.includes(channelId);
    if (!initSub && curSub) return ch.subscriberCount + 1;
    if (initSub && !curSub) return Math.max(0, ch.subscriberCount - 1);
    return ch.subscriberCount;
  };

  const navItems: { id: RouteName; label: string; icon: typeof Home }[] = [
    { id: 'home', label: 'Trang chủ', icon: Home },
    { id: 'shorts', label: 'Shorts', icon: PlaySquare },
    { id: 'subscriptions', label: 'Đăng ký', icon: Tv },
    { id: 'library', label: 'Thư viện', icon: Library },
  ];

  const showBottomNav = ['home', 'shorts', 'subscriptions', 'library'].includes(route);

  const renderCompactRow = (
    video: Video,
    onDelete?: () => void,
    deleteLabel = 'Xóa',
  ) => {
    const ch = getChannel(video.channelId);
    return (
      <div
        key={video.id}
        className="group flex items-start gap-3 rounded-xl p-1.5 transition-colors hover:bg-zinc-100/70 dark:hover:bg-[#1A1A1F]"
      >
        <button
          type="button"
          onClick={() => openVideo(video.id)}
          className="flex min-w-0 flex-1 items-start gap-3 text-left"
        >
          <VideoThumbnail
            video={video}
            className="aspect-video w-36 shrink-0 rounded-xl sm:w-44"
          />
          <div className="min-w-0 flex-1 py-0.5">
            <h4 className="line-clamp-2 text-sm font-semibold leading-snug text-[#0F0F10] dark:text-[#F5F5F7]">
              {video.title}
            </h4>
            <p className="mt-1 truncate text-xs text-zinc-600 dark:text-zinc-400">
              {ch?.name}
            </p>
            <p className="mt-0.5 text-xs tabular-nums text-zinc-500 dark:text-zinc-400">
              {formatViews(video.views)} · {video.uploadDate}
            </p>
          </div>
        </button>
        {onDelete && (
          <button
            type="button"
            onClick={onDelete}
            aria-label={deleteLabel}
            className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-zinc-500 transition-colors hover:bg-zinc-200 hover:text-[#E52D27] dark:text-zinc-400 dark:hover:bg-zinc-800"
          >
            <Trash2 className="h-4 w-4" />
          </button>
        )}
      </div>
    );
  };

  return (
    <div className="min-h-screen bg-white text-[#0F0F10] dark:bg-[#0F0F11] dark:text-[#F5F5F7]">
      {/* Sticky Single-Row Top Bar (<= 56px mobile height) */}
      <header className="sticky top-0 z-30 flex h-14 items-center justify-between gap-4 border-b border-zinc-200/80 bg-white/95 px-4 backdrop-blur-md dark:border-zinc-800/80 dark:bg-[#0F0F11]/95 lg:px-6">
        <button
          type="button"
          onClick={() => setRoute('home')}
          className="flex shrink-0 items-center gap-2 whitespace-nowrap"
        >
          <span className="flex h-6 w-8 items-center justify-center rounded-md bg-[#E52D27] text-white">
            <Play className="h-3.5 w-3.5 translate-x-[0.5px] fill-white" />
          </span>
          <span className="font-display text-base font-bold tracking-tight">
            YouTube Custom
          </span>
        </button>

        {/* Desktop quick search trigger */}
        <form
          onSubmit={(e) => {
            e.preventDefault();
            commitSearch(searchQuery);
            setRoute('search');
          }}
          className="hidden max-w-md flex-1 items-center rounded-full border border-zinc-200 bg-zinc-50 px-3.5 py-1.5 transition-colors focus-within:border-[#E52D27] dark:border-zinc-800 dark:bg-[#1A1A1F] md:flex"
        >
          <Search className="mr-2.5 h-4 w-4 shrink-0 text-zinc-500" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            onFocus={() => {
              if (route !== 'search') setRoute('search');
            }}
            placeholder="Tìm kiếm video hoặc tên kênh..."
            className="min-w-0 flex-1 bg-transparent text-sm outline-none placeholder:text-zinc-500"
          />
          {searchQuery && (
            <button
              type="button"
              onClick={() => setSearchQuery('')}
              aria-label="Xóa từ khóa"
              className="ml-1 rounded-full p-0.5 text-zinc-500 hover:bg-zinc-200 dark:hover:bg-zinc-700"
            >
              <X className="h-4 w-4" />
            </button>
          )}
        </form>

        <div className="flex shrink-0 items-center gap-1.5 sm:gap-2">
          <button
            type="button"
            onClick={() => setRoute('search')}
            aria-label="Tìm kiếm"
            className="flex h-10 w-10 items-center justify-center rounded-full text-zinc-700 transition-colors hover:bg-zinc-100 dark:text-zinc-200 dark:hover:bg-zinc-800 md:hidden"
          >
            <Search className="h-5 w-5" />
          </button>
          <button
            type="button"
            onClick={() => setShowNotifications(true)}
            aria-label="Thông báo"
            className="flex h-10 w-10 items-center justify-center rounded-full text-zinc-700 transition-colors hover:bg-zinc-100 dark:text-zinc-200 dark:hover:bg-zinc-800"
          >
            <Bell className="h-5 w-5" />
          </button>
          <button
            type="button"
            onClick={() => setRoute('profile')}
            aria-label="Hồ sơ cá nhân"
            className="ml-0.5 flex h-8 w-8 items-center justify-center rounded-full bg-[#E52D27] text-xs font-bold text-white transition-transform hover:scale-105 active:scale-95"
          >
            {getInitials(state.user.name)}
          </button>
        </div>
      </header>

      <div className="flex">
        {/* Desktop Navigation Rail */}
        <aside className="sticky top-14 hidden h-[calc(100vh-56px)] w-56 shrink-0 flex-col justify-between border-r border-zinc-200/80 px-3 py-4 dark:border-zinc-800/80 lg:flex">
          <nav className="space-y-1">
            {navItems.map((item) => {
              const Icon = item.icon;
              const active = route === item.id;
              return (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => setRoute(item.id)}
                  className={`flex min-h-[42px] w-full items-center gap-3.5 rounded-xl px-3.5 text-sm font-medium transition-colors ${
                    active
                      ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                      : 'text-zinc-700 hover:bg-zinc-100 dark:text-zinc-300 dark:hover:bg-[#1A1A1F]'
                  }`}
                >
                  <Icon className="h-5 w-5 shrink-0" />
                  <span className="whitespace-nowrap">{item.label}</span>
                </button>
              );
            })}
            <button
              type="button"
              onClick={() => setRoute('profile')}
              className={`flex min-h-[42px] w-full items-center gap-3.5 rounded-xl px-3.5 text-sm font-medium transition-colors ${
                route === 'profile'
                  ? 'bg-[#FDE8E7] text-[#E52D27] dark:bg-[#421514] dark:text-[#FF8A85]'
                  : 'text-zinc-700 hover:bg-zinc-100 dark:text-zinc-300 dark:hover:bg-[#1A1A1F]'
              }`}
            >
              <User className="h-5 w-5 shrink-0" />
              <span className="whitespace-nowrap">Hồ sơ</span>
            </button>
          </nav>

          <button
            type="button"
            onClick={() => setShowProjectDocs(true)}
            className="flex items-center gap-2.5 rounded-xl bg-zinc-100 px-3.5 py-2.5 text-left text-xs font-medium text-zinc-700 transition-colors hover:bg-zinc-200 dark:bg-[#1A1A1F] dark:text-zinc-300 dark:hover:bg-zinc-800"
          >
            <FolderGit2 className="h-4 w-4 shrink-0 text-[#E52D27]" />
            <span className="truncate">Mã nguồn Kotlin</span>
          </button>
        </aside>

        {/* Main View Area */}
        <main className={`min-w-0 flex-1 ${showBottomNav ? 'pb-20 lg:pb-8' : 'pb-8'}`}>
          {/* HOME */}
          {route === 'home' && (
            <div className="mx-auto max-w-[1440px]">
              {/* Interactive Category Filter Bar */}
              <div className="no-scrollbar sticky top-14 z-20 flex items-center gap-2 overflow-x-auto border-b border-zinc-200/80 bg-white/95 px-4 py-2.5 backdrop-blur-md dark:border-zinc-800/80 dark:bg-[#0F0F11]/95 lg:px-6">
                {CATEGORIES.map((cat) => {
                  const active = cat === selectedCategory;
                  return (
                    <button
                      key={cat}
                      type="button"
                      onClick={() => setSelectedCategory(cat)}
                      className={`min-h-[36px] shrink-0 whitespace-nowrap rounded-lg px-3.5 text-sm font-medium transition-colors ${
                        active
                          ? 'bg-[#0F0F10] text-white dark:bg-[#F5F5F7] dark:text-[#0F0F10]'
                          : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800'
                      }`}
                    >
                      {cat}
                    </button>
                  );
                })}
              </div>

              <div className="grid grid-cols-1 gap-x-5 gap-y-7 px-4 py-5 sm:grid-cols-2 lg:grid-cols-3 lg:px-6 xl:grid-cols-4">
                {homeVideos.map((video) => {
                  const ch = getChannel(video.channelId);
                  return (
                    <article key={video.id} className="group flex flex-col">
                      <button
                        type="button"
                        onClick={() => openVideo(video.id)}
                        className="w-full overflow-hidden rounded-2xl text-left"
                      >
                        <VideoThumbnail
                          video={video}
                          className="aspect-video w-full"
                        />
                      </button>
                      <div className="mt-3 flex items-start gap-3">
                        <button
                          type="button"
                          onClick={() => openVideo(video.id)}
                          aria-label={ch?.name ?? 'Kênh'}
                          className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-xs font-bold text-white"
                          style={{ backgroundColor: ch?.color ?? '#E52D27' }}
                        >
                          {getInitials(ch?.name ?? 'YC')}
                        </button>
                        <button
                          type="button"
                          onClick={() => openVideo(video.id)}
                          className="min-w-0 flex-1 text-left"
                        >
                          <h3 className="line-clamp-2 font-display text-[15px] font-semibold leading-snug text-[#0F0F10] dark:text-[#F5F5F7]">
                            {video.title}
                          </h3>
                          <p className="mt-1 text-xs leading-relaxed text-zinc-600 dark:text-zinc-400">
                            <span>{ch?.name}</span>
                            <span className="mx-1.5">·</span>
                            <span className="tabular-nums">{formatViews(video.views)}</span>
                            <span className="mx-1.5">·</span>
                            <span>{video.uploadDate}</span>
                          </p>
                        </button>
                        <button
                          type="button"
                          onClick={() => setMenuVideo(video)}
                          aria-label="Tùy chọn video"
                          className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full text-zinc-500 transition-colors hover:bg-zinc-100 hover:text-zinc-900 dark:text-zinc-400 dark:hover:bg-zinc-800 dark:hover:text-white"
                        >
                          <MoreVertical className="h-4 w-4" />
                        </button>
                      </div>
                    </article>
                  );
                })}
              </div>
            </div>
          )}

          {/* SEARCH */}
          {route === 'search' && (
            <div className="mx-auto max-w-4xl px-4 py-5 lg:px-6">
              <div className="flex items-center gap-2 md:hidden">
                <button
                  type="button"
                  onClick={() => setRoute('home')}
                  aria-label="Quay lại"
                  className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full hover:bg-zinc-100 dark:hover:bg-zinc-800"
                >
                  <ArrowLeft className="h-5 w-5" />
                </button>
                <form
                  onSubmit={(e) => {
                    e.preventDefault();
                    commitSearch(searchQuery);
                  }}
                  className="flex flex-1 items-center rounded-xl bg-zinc-100 px-3 py-2 dark:bg-[#1A1A1F]"
                >
                  <Search className="mr-2 h-4 w-4 text-zinc-500" />
                  <input
                    type="text"
                    autoFocus
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    placeholder="Tìm video hoặc tên kênh..."
                    className="min-w-0 flex-1 bg-transparent text-sm outline-none"
                  />
                  {searchQuery && (
                    <button
                      type="button"
                      onClick={() => setSearchQuery('')}
                      aria-label="Xóa nội dung"
                      className="text-zinc-500"
                    >
                      <X className="h-4 w-4" />
                    </button>
                  )}
                </form>
              </div>

              <div className="no-scrollbar mt-3 flex items-center gap-2 overflow-x-auto pb-2 md:mt-0">
                {CATEGORIES.map((cat) => {
                  const active = cat === searchCategory;
                  return (
                    <button
                      key={cat}
                      type="button"
                      onClick={() => setSearchCategory(cat)}
                      className={`min-h-[36px] shrink-0 whitespace-nowrap rounded-lg px-3.5 text-sm font-medium transition-colors ${
                        active
                          ? 'bg-[#0F0F10] text-white dark:bg-[#F5F5F7] dark:text-[#0F0F10]'
                          : 'bg-zinc-100 text-zinc-800 hover:bg-zinc-200 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800'
                      }`}
                    >
                      {cat}
                    </button>
                  );
                })}
              </div>

              {!searchQuery.trim() && searchCategory === 'Tất cả' ? (
                <div className="mt-5 space-y-6">
                  {state.searchHistory.length > 0 && (
                    <section>
                      <div className="mb-2 flex items-center justify-between">
                        <h2 className="font-display text-base font-bold">
                          Tìm kiếm gần đây
                        </h2>
                        <button
                          type="button"
                          onClick={() =>
                            setState((prev) => ({ ...prev, searchHistory: [] }))
                          }
                          className="text-xs font-semibold text-[#E52D27] hover:underline"
                        >
                          Xóa tất cả
                        </button>
                      </div>
                      <div className="divide-y divide-zinc-200 dark:divide-zinc-800">
                        {state.searchHistory.map((item) => (
                          <div
                            key={item.id}
                            className="flex items-center gap-3 py-2.5"
                          >
                            <button
                              type="button"
                              onClick={() => commitSearch(item.keyword)}
                              className="flex min-w-0 flex-1 items-center gap-3 text-left text-sm"
                            >
                              <History className="h-4 w-4 shrink-0 text-zinc-500" />
                              <span className="truncate">{item.keyword}</span>
                            </button>
                            <button
                              type="button"
                              onClick={() =>
                                setState((prev) => ({
                                  ...prev,
                                  searchHistory: prev.searchHistory.filter(
                                    (s) => s.id !== item.id,
                                  ),
                                }))
                              }
                              aria-label="Xóa từ khóa này"
                              className="flex h-8 w-8 items-center justify-center rounded-full text-zinc-400 hover:bg-zinc-100 hover:text-zinc-800 dark:hover:bg-zinc-800 dark:hover:text-white"
                            >
                              <X className="h-4 w-4" />
                            </button>
                          </div>
                        ))}
                      </div>
                    </section>
                  )}

                  <section>
                    <h2 className="mb-3 font-display text-base font-bold">
                      Gợi ý từ khóa
                    </h2>
                    <div className="flex flex-wrap gap-2">
                      {SUGGESTED_KEYWORDS.map((kw) => (
                        <button
                          key={kw}
                          type="button"
                          onClick={() => commitSearch(kw)}
                          className="rounded-lg bg-zinc-100 px-3.5 py-2 text-sm font-medium text-zinc-800 transition-colors hover:bg-zinc-200 dark:bg-[#1A1A1F] dark:text-zinc-200 dark:hover:bg-zinc-800"
                        >
                          {kw}
                        </button>
                      ))}
                    </div>
                  </section>
                </div>
              ) : searchResults.length === 0 ? (
                <div className="flex flex-col items-center py-16 text-center">
                  <Search className="mb-3 h-10 w-10 text-zinc-400" />
                  <p className="font-display text-base font-semibold">
                    Không tìm thấy kết quả phù hợp
                  </p>
                  <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
                    Hãy thử từ khóa khác hoặc đặt lại bộ lọc danh mục.
                  </p>
                  <button
                    type="button"
                    onClick={() => {
                      setSearchQuery('');
                      setSearchCategory('Tất cả');
                    }}
                    className="mt-4 rounded-xl bg-[#E52D27] px-4 py-2 text-sm font-semibold text-white"
                  >
                    Đặt lại tìm kiếm
                  </button>
                </div>
              ) : (
                <div className="mt-4 space-y-2">
                  <p className="px-1.5 text-xs tabular-nums text-zinc-500 dark:text-zinc-400">
                    {searchResults.length} kết quả tìm kiếm
                  </p>
                  {searchResults.map((v) => renderCompactRow(v))}
                </div>
              )}
            </div>
          )}

          {/* VIDEO DETAIL */}
          {route === 'detail' && (
            <VideoDetailView
              video={activeVideo}
              channel={getChannel(activeVideo.channelId)}
              recommended={recommendedVideos}
              comments={getComments(activeVideo.id)}
              isLiked={state.likedVideoIds.includes(activeVideo.id)}
              isDisliked={state.dislikedVideoIds.includes(activeVideo.id)}
              isSaved={state.savedVideoIds.includes(activeVideo.id)}
              isFavorite={state.favoriteVideoIds.includes(activeVideo.id)}
              isSubscribed={state.subscribedChannelIds.includes(
                activeVideo.channelId,
              )}
              effectiveLikeCount={
                activeVideo.likeCount +
                (state.likedVideoIds.includes(activeVideo.id) ? 1 : 0)
              }
              effectiveSubscriberCount={effectiveSubscriberCount(
                activeVideo.channelId,
              )}
              getChannel={getChannel}
              onBack={() => setRoute('home')}
              onSelectVideo={openVideo}
              onToggleLike={() => toggleLike(activeVideo.id)}
              onToggleDislike={() => toggleDislike(activeVideo.id)}
              onToggleSave={() => toggleSave(activeVideo.id)}
              onToggleFavorite={() => toggleFavorite(activeVideo.id)}
              onToggleSubscribe={() => toggleSubscribe(activeVideo.channelId)}
              onShare={() => setShareVideo(activeVideo)}
              onAddComment={(text) => addComment(activeVideo.id, text)}
            />
          )}

          {/* SHORTS */}
          {route === 'shorts' && (
            <ShortsView
              shorts={filteredShorts}
              searchQuery={shortsQuery}
              onSearchChange={setShortsQuery}
              likedIds={state.likedVideoIds}
              subscribedIds={state.subscribedChannelIds}
              getChannel={getChannel}
              getComments={getComments}
              onToggleLike={toggleLike}
              onToggleSubscribe={toggleSubscribe}
              onAddComment={addComment}
              onShare={(v) => setShareVideo(v)}
            />
          )}

          {/* SUBSCRIPTIONS */}
          {route === 'subscriptions' && (
            <div className="mx-auto max-w-4xl px-4 py-6 lg:px-6">
              <div className="border-b border-zinc-200 pb-4 dark:border-zinc-800">
                <h1 className="font-display text-2xl font-bold">
                  Kênh đã đăng ký
                </h1>
                <p className="mt-1 text-sm tabular-nums text-zinc-500 dark:text-zinc-400">
                  {subscribedChannels.length} kênh đang theo dõi
                </p>
              </div>

              {subscribedChannels.length === 0 ? (
                <div className="flex flex-col items-center py-20 text-center">
                  <Tv className="mb-3 h-11 w-11 text-zinc-400" />
                  <h2 className="font-display text-lg font-semibold">
                    Chưa có kênh nào được đăng ký
                  </h2>
                  <p className="mt-1 max-w-sm text-sm text-zinc-500 dark:text-zinc-400">
                    Hãy khám phá Trang chủ và đăng ký những kênh bạn yêu thích để
                    cập nhật video mới nhất.
                  </p>
                  <button
                    type="button"
                    onClick={() => setRoute('home')}
                    className="mt-5 rounded-xl bg-[#E52D27] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#C8201B]"
                  >
                    Khám phá video
                  </button>
                </div>
              ) : (
                <div className="divide-y divide-zinc-200 dark:divide-zinc-800">
                  {subscribedChannels.map((ch) => {
                    const latest =
                      VIDEOS.find((v) => v.channelId === ch.id) ??
                      SHORTS.find((v) => v.channelId === ch.id);
                    return (
                      <div key={ch.id} className="space-y-3 py-5">
                        <div className="flex items-center justify-between gap-3">
                          <div className="flex min-w-0 items-center gap-3">
                            <div
                              className="flex h-11 w-11 shrink-0 items-center justify-center rounded-full text-sm font-bold text-white"
                              style={{ backgroundColor: ch.color }}
                            >
                              {getInitials(ch.name)}
                            </div>
                            <div className="min-w-0">
                              <h2 className="truncate font-display text-base font-bold">
                                {ch.name}
                              </h2>
                              <p className="text-xs tabular-nums text-zinc-500 dark:text-zinc-400">
                                {formatSubscribers(effectiveSubscriberCount(ch.id))}
                              </p>
                            </div>
                          </div>
                          <button
                            type="button"
                            onClick={() => toggleSubscribe(ch.id)}
                            className="min-h-[38px] shrink-0 whitespace-nowrap rounded-xl border border-zinc-300 px-3.5 text-sm font-medium transition-colors hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-800"
                          >
                            Hủy đăng ký
                          </button>
                        </div>
                        {latest && renderCompactRow(latest)}
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {/* LIBRARY */}
          {route === 'library' && (
            <div className="mx-auto max-w-4xl space-y-8 px-4 py-6 lg:px-6">
              <div className="border-b border-zinc-200 pb-4 dark:border-zinc-800">
                <h1 className="font-display text-2xl font-bold">Thư viện</h1>
                <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
                  Dữ liệu được lưu cục bộ trên thiết bị của bạn
                </p>
              </div>

              {/* 1. Recently Watched */}
              <section>
                <h2 className="mb-3 font-display text-base font-bold">
                  Video đã xem gần đây
                </h2>
                {state.watchHistory.length === 0 ? (
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    Bạn chưa xem video nào gần đây.
                  </p>
                ) : (
                  <div className="space-y-2">
                    {state.watchHistory
                      .slice(0, 3)
                      .map((entry) => getVideo(entry.videoId))
                      .filter((v): v is Video => Boolean(v))
                      .map((v) => renderCompactRow(v))}
                  </div>
                )}
              </section>

              {/* 2. Liked */}
              <section className="border-t border-zinc-200 pt-6 dark:border-zinc-800">
                <h2 className="mb-3 font-display text-base font-bold">
                  Video đã thích ({state.likedVideoIds.length})
                </h2>
                {state.likedVideoIds.length === 0 ? (
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    Nhấn Thích trên video để lưu vào mục này.
                  </p>
                ) : (
                  <div className="space-y-2">
                    {state.likedVideoIds
                      .map((id) => getVideo(id))
                      .filter((v): v is Video => Boolean(v))
                      .map((v) => renderCompactRow(v))}
                  </div>
                )}
              </section>

              {/* 3. Saved */}
              <section className="border-t border-zinc-200 pt-6 dark:border-zinc-800">
                <h2 className="mb-3 font-display text-base font-bold">
                  Video đã lưu ({state.savedVideoIds.length})
                </h2>
                {state.savedVideoIds.length === 0 ? (
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    Chưa có video nào trong danh sách xem sau.
                  </p>
                ) : (
                  <div className="space-y-2">
                    {state.savedVideoIds
                      .map((id) => getVideo(id))
                      .filter((v): v is Video => Boolean(v))
                      .map((v) =>
                        renderCompactRow(
                          v,
                          () => toggleSave(v.id),
                          'Xóa khỏi video đã lưu',
                        ),
                      )}
                  </div>
                )}
              </section>

              {/* 4. Favorites */}
              <section className="border-t border-zinc-200 pt-6 dark:border-zinc-800">
                <h2 className="mb-3 font-display text-base font-bold">
                  Danh sách video yêu thích ({state.favoriteVideoIds.length})
                </h2>
                {state.favoriteVideoIds.length === 0 ? (
                  <p className="text-sm text-zinc-500 dark:text-zinc-400">
                    Chưa có video yêu thích nào.
                  </p>
                ) : (
                  <div className="space-y-2">
                    {state.favoriteVideoIds
                      .map((id) => getVideo(id))
                      .filter((v): v is Video => Boolean(v))
                      .map((v) =>
                        renderCompactRow(
                          v,
                          () => toggleFavorite(v.id),
                          'Xóa khỏi danh sách yêu thích',
                        ),
                      )}
                  </div>
                )}
              </section>

              {/* 5. Full Watch History */}
              <section className="border-t border-zinc-200 pt-6 dark:border-zinc-800">
                <div className="mb-3 flex items-center justify-between">
                  <h2 className="font-display text-base font-bold">
                    Lịch sử xem ({state.watchHistory.length})
                  </h2>
                  {state.watchHistory.length > 0 && (
                    <button
                      type="button"
                      onClick={() => setShowClearHistoryConfirm(true)}
                      className="text-sm font-semibold text-[#E52D27] hover:underline"
                    >
                      Xóa lịch sử
                    </button>
                  )}
                </div>
                {state.watchHistory.length === 0 ? (
                  <div className="flex flex-col items-center rounded-2xl bg-zinc-50 py-10 text-center dark:bg-[#1A1A1F]">
                    <Clock className="mb-2 h-8 w-8 text-zinc-400" />
                    <p className="text-sm font-medium">Lịch sử xem đang trống</p>
                    <p className="mt-0.5 text-xs text-zinc-500 dark:text-zinc-400">
                      Các video bạn mở sẽ tự động hiển thị tại đây.
                    </p>
                  </div>
                ) : (
                  <div className="space-y-2">
                    {state.watchHistory
                      .map((entry) => getVideo(entry.videoId))
                      .filter((v): v is Video => Boolean(v))
                      .map((v) =>
                        renderCompactRow(
                          v,
                          () => {
                            setState((prev) => ({
                              ...prev,
                              watchHistory: prev.watchHistory.filter(
                                (h) => h.videoId !== v.id,
                              ),
                            }));
                            showToast('Đã xóa khỏi lịch sử xem');
                          },
                          'Xóa mục lịch sử',
                        ),
                      )}
                  </div>
                )}
              </section>
            </div>
          )}

          {/* PROFILE */}
          {route === 'profile' && (
            <div className="mx-auto max-w-2xl px-4 py-6 lg:px-6">
              <div className="mb-4 flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => setRoute('home')}
                  aria-label="Quay lại"
                  className="flex h-10 w-10 items-center justify-center rounded-full hover:bg-zinc-100 dark:hover:bg-zinc-800 lg:hidden"
                >
                  <ArrowLeft className="h-5 w-5" />
                </button>
                <h1 className="font-display text-2xl font-bold">Hồ sơ cá nhân</h1>
              </div>

              <div className="flex flex-col items-center rounded-2xl bg-zinc-50 px-6 py-8 text-center dark:bg-[#1A1A1F]">
                <div className="flex h-20 w-20 items-center justify-center rounded-full bg-[#E52D27] font-display text-2xl font-bold text-white">
                  {getInitials(state.user.name)}
                </div>
                <h2 className="mt-4 font-display text-xl font-bold">
                  {state.user.name}
                </h2>
                <p className="mt-1 text-sm text-zinc-500 dark:text-zinc-400">
                  {state.user.email}
                </p>
                <button
                  type="button"
                  onClick={() => setShowEditProfile(true)}
                  className="mt-5 flex min-h-[42px] items-center gap-2 rounded-xl bg-[#E52D27] px-5 py-2 text-sm font-semibold text-white transition-colors hover:bg-[#C8201B]"
                >
                  <Edit3 className="h-4 w-4" />
                  Chỉnh sửa hồ sơ
                </button>
              </div>

              <div className="mt-6 divide-y divide-zinc-200 rounded-2xl border border-zinc-200 dark:divide-zinc-800 dark:border-zinc-800">
                {/* Light / Dark Mode Switch */}
                <button
                  type="button"
                  onClick={() =>
                    setState((prev) => ({ ...prev, isDarkMode: !prev.isDarkMode }))
                  }
                  className="flex w-full items-center justify-between gap-4 px-5 py-4 text-left transition-colors hover:bg-zinc-50 dark:hover:bg-[#1A1A1F]"
                >
                  <div className="flex items-center gap-3.5">
                    {state.isDarkMode ? (
                      <Moon className="h-5 w-5" />
                    ) : (
                      <Sun className="h-5 w-5" />
                    )}
                    <div>
                      <p className="text-sm font-semibold">
                        Giao diện tối (Dark Mode)
                      </p>
                      <p className="text-xs text-zinc-500 dark:text-zinc-400">
                        {state.isDarkMode
                          ? 'Đang sử dụng nền tối'
                          : 'Đang sử dụng nền sáng'}
                      </p>
                    </div>
                  </div>
                  <span
                    className={`relative h-6 w-11 shrink-0 rounded-full transition-colors ${
                      state.isDarkMode ? 'bg-[#E52D27]' : 'bg-zinc-300 dark:bg-zinc-700'
                    }`}
                  >
                    <span
                      className={`absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${
                        state.isDarkMode ? 'translate-x-[22px]' : 'translate-x-0.5'
                      }`}
                    />
                  </span>
                </button>

                {/* Notifications Switch */}
                <button
                  type="button"
                  onClick={() =>
                    setState((prev) => ({
                      ...prev,
                      notificationsEnabled: !prev.notificationsEnabled,
                    }))
                  }
                  className="flex w-full items-center justify-between gap-4 px-5 py-4 text-left transition-colors hover:bg-zinc-50 dark:hover:bg-[#1A1A1F]"
                >
                  <div className="flex items-center gap-3.5">
                    <Bell className="h-5 w-5" />
                    <div>
                      <p className="text-sm font-semibold">
                        Thông báo video mới
                      </p>
                      <p className="text-xs text-zinc-500 dark:text-zinc-400">
                        {state.notificationsEnabled
                          ? 'Đang bật thông báo trong ứng dụng'
                          : 'Đã tắt thông báo'}
                      </p>
                    </div>
                  </div>
                  <span
                    className={`relative h-6 w-11 shrink-0 rounded-full transition-colors ${
                      state.notificationsEnabled
                        ? 'bg-[#E52D27]'
                        : 'bg-zinc-300 dark:bg-zinc-700'
                    }`}
                  >
                    <span
                      className={`absolute top-0.5 h-5 w-5 rounded-full bg-white shadow transition-transform ${
                        state.notificationsEnabled
                          ? 'translate-x-[22px]'
                          : 'translate-x-0.5'
                      }`}
                    />
                  </span>
                </button>

                {/* Android Project Docs */}
                <button
                  type="button"
                  onClick={() => setShowProjectDocs(true)}
                  className="flex w-full items-center gap-3.5 px-5 py-4 text-left transition-colors hover:bg-zinc-50 dark:hover:bg-[#1A1A1F]"
                >
                  <FolderGit2 className="h-5 w-5 text-[#E52D27]" />
                  <div>
                    <p className="text-sm font-semibold">
                      Cấu trúc mã nguồn Android (Kotlin)
                    </p>
                    <p className="text-xs text-zinc-500 dark:text-zinc-400">
                      Xem danh sách file Kotlin, Gradle, README.md & nhatky.md
                    </p>
                  </div>
                </button>

                {/* About */}
                <button
                  type="button"
                  onClick={() => setShowAbout(true)}
                  className="flex w-full items-center gap-3.5 px-5 py-4 text-left transition-colors hover:bg-zinc-50 dark:hover:bg-[#1A1A1F]"
                >
                  <Info className="h-5 w-5" />
                  <div>
                    <p className="text-sm font-semibold">Giới thiệu ứng dụng</p>
                    <p className="text-xs text-zinc-500 dark:text-zinc-400">
                      Phiên bản 1.0.0 · com.example.youtube_custom
                    </p>
                  </div>
                </button>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* Fixed Mobile Bottom Navigation Bar */}
      {showBottomNav && (
        <nav
          aria-label="Điều hướng chính"
          className="fixed inset-x-0 bottom-0 z-30 grid h-16 grid-cols-4 border-t border-zinc-200 bg-white/95 backdrop-blur-md dark:border-zinc-800 dark:bg-[#0F0F11]/95 lg:hidden"
        >
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = route === item.id;
            return (
              <button
                key={item.id}
                type="button"
                onClick={() => setRoute(item.id)}
                className={`flex min-h-[44px] flex-col items-center justify-center gap-1 transition-colors ${
                  active
                    ? 'text-[#E52D27]'
                    : 'text-zinc-600 dark:text-zinc-400'
                }`}
              >
                <Icon className="h-5 w-5" />
                <span className="text-[11px] font-medium leading-none">
                  {item.label}
                </span>
              </button>
            );
          })}
        </nav>
      )}

      {/* Overlays & Modals */}
      {menuVideo && (
        <VideoOptionsSheet
          video={menuVideo}
          isSaved={state.savedVideoIds.includes(menuVideo.id)}
          isFavorite={state.favoriteVideoIds.includes(menuVideo.id)}
          onToggleSave={() => toggleSave(menuVideo.id)}
          onToggleFavorite={() => toggleFavorite(menuVideo.id)}
          onShare={() => setShareVideo(menuVideo)}
          onClose={() => setMenuVideo(null)}
        />
      )}

      {shareVideo && (
        <ShareModal
          video={shareVideo}
          channel={getChannel(shareVideo.channelId)}
          onCopied={() => showToast('Đã sao chép liên kết chia sẻ')}
          onClose={() => setShareVideo(null)}
        />
      )}

      {showNotifications && (
        <NotificationsSheet
          notifications={NOTIFICATIONS}
          enabled={state.notificationsEnabled}
          onSelectVideo={openVideo}
          onClose={() => setShowNotifications(false)}
        />
      )}

      {showEditProfile && (
        <EditProfileModal
          user={state.user}
          onSave={(name, email) => {
            setState((prev) => ({
              ...prev,
              user: { ...prev.user, name, email },
            }));
            showToast('Đã cập nhật hồ sơ');
            return true;
          }}
          onClose={() => setShowEditProfile(false)}
        />
      )}

      {showClearHistoryConfirm && (
        <ConfirmDialog
          title="Xóa toàn bộ lịch sử xem?"
          description="Thao tác này sẽ xóa toàn bộ danh sách video đã xem đang được lưu cục bộ."
          confirmLabel="Xóa tất cả"
          onConfirm={() => {
            setState((prev) => ({ ...prev, watchHistory: [] }));
            showToast('Đã xóa toàn bộ lịch sử xem');
          }}
          onClose={() => setShowClearHistoryConfirm(false)}
        />
      )}

      {showAbout && (
        <ConfirmDialog
          title="Giới thiệu YouTube Custom"
          description="Ứng dụng Android mô phỏng nền tảng video phục vụ học phần Phát triển ứng dụng trên thiết bị di động (TEE0419), sử dụng Kotlin, Jetpack Compose, Material Design 3, MVVM và lưu trữ cục bộ bằng DataStore Preferences. Sản phẩm không kết nối tài khoản hay API chính thức của Google."
          confirmLabel="Đã hiểu"
          onConfirm={() => undefined}
          onClose={() => setShowAbout(false)}
        />
      )}

      {showProjectDocs && (
        <ProjectDocsModal onClose={() => setShowProjectDocs(false)} />
      )}

      <ToastBanner message={toast} />
    </div>
  );
}
