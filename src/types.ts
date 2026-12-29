export type Category =
  | 'Tất cả'
  | 'Âm nhạc'
  | 'Gaming'
  | 'Tin tức'
  | 'Học tập'
  | 'Công nghệ'
  | 'Giải trí';

export const CATEGORIES: Category[] = [
  'Tất cả',
  'Âm nhạc',
  'Gaming',
  'Tin tức',
  'Học tập',
  'Công nghệ',
  'Giải trí',
];

export type RouteName =
  | 'home'
  | 'search'
  | 'shorts'
  | 'subscriptions'
  | 'library'
  | 'profile'
  | 'detail';

export interface Video {
  id: string;
  title: string;
  description: string;
  thumbnail: string;
  videoUrl: string;
  duration: string;
  durationSeconds: number;
  views: number;
  uploadDate: string;
  category: Exclude<Category, 'Tất cả'>;
  channelId: string;
  likeCount: number;
  isShort?: boolean;
  accentFrom: string;
  accentTo: string;
  motif: 'music' | 'tech' | 'gaming' | 'news' | 'study' | 'travel' | 'cinema' | 'desk';
}

export interface Channel {
  id: string;
  name: string;
  handle: string;
  subscriberCount: number;
  description: string;
  color: string;
}

export interface CommentItem {
  id: string;
  videoId: string;
  username: string;
  content: string;
  createdAt: string;
  likes: number;
}

export interface UserProfile {
  id: string;
  name: string;
  email: string;
}

export interface SearchHistoryItem {
  id: string;
  keyword: string;
  createdAt: number;
}

export interface WatchHistoryEntry {
  videoId: string;
  watchedAt: number;
}

export interface AppNotification {
  id: string;
  title: string;
  message: string;
  timeAgo: string;
  videoId: string;
}

export interface PersistedState {
  likedVideoIds: string[];
  dislikedVideoIds: string[];
  savedVideoIds: string[];
  favoriteVideoIds: string[];
  subscribedChannelIds: string[];
  watchHistory: WatchHistoryEntry[];
  searchHistory: SearchHistoryItem[];
  userComments: CommentItem[];
  user: UserProfile;
  isDarkMode: boolean;
  notificationsEnabled: boolean;
}
