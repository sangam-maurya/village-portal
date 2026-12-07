package com.example.main.service;

import com.example.main.Excepction.ResourceNotFound;
import com.example.main.entity.News;
import com.example.main.entity.Notification;
import com.example.main.entity.VillageUserSignup;
import com.example.main.payload.NewsDto;
import com.example.main.reposetry.NewsRepository;
import com.example.main.reposetry.NotificationRepository;
import com.example.main.reposetry.VillageUserSignupRepository;
import com.example.main.service.Interface.NewsService;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NewsServiceImpl implements NewsService {

    private static final Logger logger =
            LoggerFactory.getLogger(NewsServiceImpl.class);

    private final NewsRepository repository;
    private final ModelMapper mapper;
    private final NotificationRepository notificationRepository;
    private final VillageUserSignupRepository userRepository;

    public NewsServiceImpl(
            NewsRepository repository,
            ModelMapper mapper,
            NotificationRepository notificationRepository,
            VillageUserSignupRepository userRepository) {
        this.repository = repository;
        this.mapper = mapper;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    /*
    @Override
    public NewsDto createNews(NewsDto newsDto) {

        News news = mapper.map(newsDto, News.class);
        news.setPublishedAt(LocalDateTime.now());
        news.setActive(true);

        News savedNews = repository.save(news);

        // Create a notification for every registered user
        List<VillageUserSignup> users = userRepository.findAll();

        List<Notification> notifications = users.stream()
                .map(user -> {
                    Notification notification = new Notification();
                    notification.setUser(user);
                    notification.setTitle("New Village News");
                    notification.setMessage(savedNews.getTitle());
                    notification.setNewsId(savedNews.getId());
                    notification.setRead(false);
                    return notification;
                })
                .toList();

        notificationRepository.saveAll(notifications);

        return mapper.map(savedNews, NewsDto.class);
    }
    */

    @Override
    public NewsDto createNews(NewsDto newsDto, MultipartFile newsImage) throws IOException {

        logger.info("Creating new village news: {}", newsDto.getTitle());

        News news = mapper.map(newsDto, News.class);

        // Upload news image
        if (newsImage != null && !newsImage.isEmpty()) {
            logger.info("Uploading image for news");
            news.setImageData(newsImage.getBytes());
        }

        news.setPublishedAt(LocalDateTime.now());
        news.setActive(true);

        // Save news
        News savedNews = repository.save(news);

        logger.info("News saved successfully. News ID: {}", savedNews.getId());

        // Create notification for every registered user
        List<VillageUserSignup> users = userRepository.findAll();

        logger.info("Creating notifications for {} registered users", users.size());

        List<Notification> notifications = users.stream()
                .map(user -> {
                    Notification notification = new Notification();
                    notification.setUser(user);
                    notification.setTitle("New Village News");
                    notification.setMessage(savedNews.getTitle());
                    notification.setNewsId(savedNews.getId());
                    notification.setRead(false);
                    return notification;
                })
                .toList();

        if (!notifications.isEmpty()) {
            notificationRepository.saveAll(notifications);
            logger.info("Notifications saved successfully. Count: {}", notifications.size());
        }

        // Return response
        return mapper.map(savedNews, NewsDto.class);
    }

    // Admin: all news
    @Override
    @Transactional(readOnly = true)
    public List<NewsDto> getAllNews() {

        logger.info("Fetching all village news");

        return repository.findAll()
                .stream()
                .map(news -> mapper.map(news, NewsDto.class))
                .toList();
    }

    // Public: only active news
    @Override
    @Transactional(readOnly = true)
    public List<NewsDto> getPublishedNews() {

        logger.info("Fetching all published village news");

        return repository.findByActiveTrueOrderByPublishedAtDesc()
                .stream()
                .map(news -> mapper.map(news, NewsDto.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public NewsDto getNewsById(long id) {

        logger.info("Fetching village news by ID: {}", id);

        News news = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("News not found with ID: {}", id);
                    return new ResourceNotFound(
                            "News not found with id: " + id);
                });

        return mapper.map(news, NewsDto.class);
    }

    @Override
    public NewsDto updateNews(NewsDto newsDto, long id) {

        logger.info("Updating village news with ID: {}", id);

        News news = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("News not found with ID: {}", id);
                    return new ResourceNotFound(
                            "News not found with id: " + id);
                });

        if (newsDto.getTitle() != null
                && !newsDto.getTitle().isBlank()) {
            news.setTitle(newsDto.getTitle().trim());
        }

        if (newsDto.getDescription() != null
                && !newsDto.getDescription().isBlank()) {
            news.setDescription(newsDto.getDescription());
        }

        if (newsDto.getCategory() != null
                && !newsDto.getCategory().isBlank()) {
            news.setCategory(newsDto.getCategory().trim());
        }

        if (newsDto.getSourceUrl() != null) {
            news.setSourceUrl(newsDto.getSourceUrl());
        }

        News updatedNews = repository.save(news);

        logger.info("Village news updated successfully. ID: {}", id);

        return mapper.map(updatedNews, NewsDto.class);
    }

    @Override
    public void deleteNews(long id) {

        logger.info("Deleting village news with ID: {}", id);

        News news = repository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("News not found with ID: {}", id);
                    return new ResourceNotFound(
                            "News not found with id: " + id);
                });

        repository.delete(news);

        logger.info("Village news deleted successfully. ID: {}", id);
    }
}