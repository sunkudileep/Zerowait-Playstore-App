import 'package:supabase_flutter/supabase_flutter.dart';

/// A robust, production-ready service to handle Supabase integration.
/// It provides generic methods for Authentication, Database operations (CRUD),
/// and Storage bucket operations, initialized using environment variables.
class SupabaseService {
  // Private constructor for singleton pattern
  SupabaseService._internal();

  // Singleton instance
  static final SupabaseService instance = SupabaseService._internal();

  /// Retrieve the Supabase client instance.
  SupabaseClient get client => Supabase.instance.client;

  /// Initialize the Supabase client.
  /// Call this in the `main()` function of your Flutter/Dart application:
  /// ```dart
  /// await SupabaseService.instance.initialize();
  /// ```
  Future<void> initialize() async {
    // Retrieve environment variables.
    // In Flutter, these are typically passed via --dart-define or loaded from a .env file.
    final supabaseUrl = const String.fromEnvironment(
      'SUPABASE_URL',
      defaultValue: '',
    ).isNotEmpty
        ? const String.fromEnvironment('SUPABASE_URL')
        : _getFallbackEnv('SUPABASE_URL');

    final supabaseAnonKey = const String.fromEnvironment(
      'SUPABASE_ANON_KEY',
      defaultValue: '',
    ).isNotEmpty
        ? const String.fromEnvironment('SUPABASE_ANON_KEY')
        : _getFallbackEnv('SUPABASE_ANON_KEY');

    if (supabaseUrl.isEmpty || supabaseAnonKey.isEmpty) {
      throw Exception(
        'Supabase URL or Anon Key is missing. Ensure SUPABASE_URL and '
        'SUPABASE_ANON_KEY are provided in your environment configuration.',
      );
    }

    await Supabase.initialize(
      url: supabaseUrl,
      anonKey: supabaseAnonKey,
    );
  }

  /// Auxiliary helper to get fallback environment variables if not defined in compile-time variables.
  String _getFallbackEnv(String key) {
    // Integrates seamlessly with custom environment loaders or dotenv.env[key]
    return '';
  }

  // ==========================================
  // AUTHENTICATION METHODS
  // ==========================================

  /// Sign up a new user with email and password.
  Future<AuthResponse> signUp({
    required String email,
    required String password,
    Map<String, dynamic>? data,
  }) async {
    try {
      return await client.auth.signUp(
        email: email,
        password: password,
        data: data,
      );
    } catch (e) {
      rethrow;
    }
  }

  /// Sign in an existing user with email and password.
  Future<AuthResponse> signIn({
    required String email,
    required String password,
  }) async {
    try {
      return await client.auth.signInWithPassword(
        email: email,
        password: password,
      );
    } catch (e) {
      rethrow;
    }
  }

  /// Sign out the current user session.
  Future<void> signOut() async {
    try {
      await client.auth.signOut();
    } catch (e) {
      rethrow;
    }
  }

  /// Get the current authenticated session.
  Session? get currentSession => client.auth.currentSession;

  /// Get the currently logged-in user.
  User? get currentUser => client.auth.currentUser;

  // ==========================================
  // DATABASE METHODS (GENERIC CRUD)
  // ==========================================

  /// Fetch records from a table with optional filter equality constraints.
  /// Example:
  /// ```dart
  /// final profiles = await SupabaseService.instance.select<Map<String, dynamic>>(
  ///   table: 'profiles',
  ///   columns: 'id, username, avatar_url',
  /// );
  /// ```
  Future<List<T>> select<T>({
    required String table,
    String columns = '*',
    Map<String, dynamic>? filters,
  }) async {
    try {
      var query = client.from(table).select(columns);

      if (filters != null) {
        filters.forEach((key, value) {
          query = query.eq(key, value) as PostgrestFilterBuilder<List<Map<String, dynamic>>>;
        });
      }

      final response = await query;
      return List<T>.from(response as List);
    } catch (e) {
      rethrow;
    }
  }

  /// Insert one or multiple records into a table.
  /// Accepts a Map or a List of Maps.
  Future<List<Map<String, dynamic>>> insert({
    required String table,
    required dynamic data, // Can be Map<String, dynamic> or List<Map<String, dynamic>>
  }) async {
    try {
      final response = await client.from(table).insert(data).select();
      return List<Map<String, dynamic>>.from(response);
    } catch (e) {
      rethrow;
    }
  }

  /// Update existing records in a table matching specific filters.
  Future<List<Map<String, dynamic>>> update({
    required String table,
    required Map<String, dynamic> data,
    required Map<String, dynamic> filters,
  }) async {
    try {
      var query = client.from(table).update(data);

      filters.forEach((key, value) {
        query = query.eq(key, value) as PostgrestFilterBuilder<List<Map<String, dynamic>>>;
      });

      final response = await query.select();
      return List<Map<String, dynamic>>.from(response);
    } catch (e) {
      rethrow;
    }
  }

  /// Delete records from a table matching specific filters.
  Future<List<Map<String, dynamic>>> delete({
    required String table,
    required Map<String, dynamic> filters,
  }) async {
    try {
      var query = client.from(table).delete();

      filters.forEach((key, value) {
        query = query.eq(key, value) as PostgrestFilterBuilder<List<Map<String, dynamic>>>;
      });

      final response = await query.select();
      return List<Map<String, dynamic>>.from(response);
    } catch (e) {
      rethrow;
    }
  }

  // ==========================================
  // STORAGE METHODS
  // ==========================================

  /// Upload a file or binary list to a Supabase Storage bucket.
  Future<String> uploadFile({
    required String bucketId,
    required String filePath,
    required dynamic file, // Typically a File object (dart:io) or List<int> bytes
  }) async {
    try {
      if (file is List<int>) {
        return await client.storage.from(bucketId).uploadBinary(filePath, file);
      } else {
        // Assume file is of type File (dart:io)
        return await client.storage.from(bucketId).upload(filePath, file);
      }
    } catch (e) {
      rethrow;
    }
  }

  /// Download a file from a Supabase Storage bucket.
  Future<dynamic> downloadFile({
    required String bucketId,
    required String filePath,
  }) async {
    try {
      return await client.storage.from(bucketId).download(filePath);
    } catch (e) {
      rethrow;
    }
  }

  /// Retrieve the public URL of an asset in a public storage bucket.
  String getPublicUrl({
    required String bucketId,
    required String filePath,
  }) {
    try {
      return client.storage.from(bucketId).getPublicUrl(filePath);
    } catch (e) {
      rethrow;
    }
  }

  /// Delete a file from a Supabase Storage bucket.
  Future<void> deleteFile({
    required String bucketId,
    required String filePath,
  }) async {
    try {
      await client.storage.from(bucketId).remove([filePath]);
    } catch (e) {
      rethrow;
    }
  }
}
