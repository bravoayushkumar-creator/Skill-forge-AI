import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';
import {
  TrendingUp,
  Briefcase,
  DollarSign,
  MapPin,
  Building2,
  Star,
  ChevronRight,
  Sparkles,
  BarChart2,
  Globe,
  Zap,
  Clock,
  Users,
  Award,
  Search,
  RefreshCw,
  ExternalLink,
  Bookmark,
  CheckCircle2,
  Trash2,
  PenLine,
  ShieldCheck,
  Upload,
  FileText,
  X,
  Send,
  GraduationCap,
  MessageSquareText,
  Rocket
} from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, RadarChart, PolarGrid, PolarAngleAxis, Radar } from 'recharts';

const CAREER_DATA = {
  'Java Backend Developer': {
    avgSalary: '₹8.5 LPA',
    medianSalary: '₹7.2 LPA',
    topSalary: '₹22 LPA',
    demandScore: 92,
    yoyGrowth: '+18%',
    openings: '45,200+',
    remotePercent: '62%',
    salaryTrend: [
      { year: '2021', salary: 6.2 }, { year: '2022', salary: 7.1 },
      { year: '2023', salary: 8.0 }, { year: '2024', salary: 9.2 },
      { year: '2025', salary: 10.8 }, { year: '2026', salary: 12.5 },
    ],
    topSkills: [
      { skill: 'Spring Boot', demand: 95 }, { skill: 'Microservices', demand: 88 },
      { skill: 'AWS / Cloud', demand: 82 }, { skill: 'Docker/K8s', demand: 79 },
      { skill: 'PostgreSQL', demand: 74 }, { skill: 'REST APIs', demand: 72 },
    ],
    topCompanies: [
      { name: 'Razorpay', rating: 4.7, openings: 180, logo: 'RZ', officialDomain: 'razorpay.com', careersUrl: 'https://razorpay.com/jobs/', verified: true },
      { name: 'PhonePe', rating: 4.6, openings: 210, logo: 'PP', officialDomain: 'phonepe.com', careersUrl: 'https://www.phonepe.com/careers/', verified: true },
      { name: 'Flipkart', rating: 4.4, openings: 340, logo: 'FL', officialDomain: 'flipkartcareers.com', careersUrl: 'https://www.flipkartcareers.com/', verified: true },
      { name: 'Swiggy', rating: 4.3, openings: 195, logo: 'SW', officialDomain: 'careers.swiggy.com', careersUrl: 'https://careers.swiggy.com/', verified: true },
      { name: 'Atlassian', rating: 4.8, openings: 160, logo: 'AT', officialDomain: 'atlassian.com', careersUrl: 'https://www.atlassian.com/company/careers', verified: true },
      { name: 'Zomato', rating: 4.2, openings: 160, logo: 'ZO', officialDomain: 'zomato.com', careersUrl: 'https://www.zomato.com/careers', verified: true },
    ],
    hotLocations: ['Bangalore', 'Hyderabad', 'Pune', 'Mumbai', 'Chennai', 'Remote'],
    radarData: [
      { subject: 'Demand', A: 92 }, { subject: 'Salary', A: 85 },
      { subject: 'Growth', A: 88 }, { subject: 'Remote', A: 75 },
      { subject: 'Stability', A: 80 }, { subject: 'Learning', A: 90 },
    ],
    insights: [
      '🔥 Spring Boot + Microservices is the #1 skill combo for 2026',
      '📈 Cloud certifications (AWS/GCP) increase salary by 25-40%',
      '🏢 Startups offer 15% higher base than MNCs with faster ownership',
      '💡 Full-stack Java devs earn 20% more than pure backend roles',
    ],
    recentJobs: [],
  },
  'Frontend Developer': {
    avgSalary: '₹7.8 LPA',
    medianSalary: '₹6.5 LPA',
    topSalary: '₹20 LPA',
    demandScore: 88,
    yoyGrowth: '+22%',
    openings: '52,000+',
    remotePercent: '71%',
    salaryTrend: [
      { year: '2021', salary: 5.5 }, { year: '2022', salary: 6.4 },
      { year: '2023', salary: 7.2 }, { year: '2024', salary: 8.5 },
      { year: '2025', salary: 10.0 }, { year: '2026', salary: 11.8 },
    ],
    topSkills: [
      { skill: 'React.js', demand: 96 }, { skill: 'TypeScript', demand: 85 },
      { skill: 'Next.js', demand: 80 }, { skill: 'Tailwind CSS', demand: 76 },
      { skill: 'GraphQL', demand: 68 }, { skill: 'Testing (Jest)', demand: 62 },
    ],
    topCompanies: [
      { name: 'Google', rating: 4.6, openings: 520, logo: 'GO', officialDomain: 'google.com', careersUrl: 'https://www.google.com/about/careers/applications/', verified: true },
      { name: 'Freshworks', rating: 4.2, openings: 280, logo: 'FR', officialDomain: 'freshworks.com', careersUrl: 'https://www.freshworks.com/company/careers/', verified: true },
      { name: 'Notion', rating: 4.8, openings: 90, logo: 'NO', officialDomain: 'notion.so', careersUrl: 'https://www.notion.so/careers', verified: true },
      { name: 'Figma', rating: 4.7, openings: 75, logo: 'FI', officialDomain: 'figma.com', careersUrl: 'https://www.figma.com/careers/', verified: true },
      { name: 'Zepto', rating: 4.1, openings: 120, logo: 'ZE', officialDomain: 'zeptonow.com', careersUrl: 'https://www.zeptonow.com/careers', verified: true },
      { name: 'Chargebee', rating: 4.3, openings: 95, logo: 'CB', officialDomain: 'chargebee.com', careersUrl: 'https://www.chargebee.com/careers/', verified: true },
    ],
    hotLocations: ['Bangalore', 'Remote', 'Hyderabad', 'Gurgaon', 'Pune', 'Mumbai'],
    radarData: [
      { subject: 'Demand', A: 88 }, { subject: 'Salary', A: 78 },
      { subject: 'Growth', A: 92 }, { subject: 'Remote', A: 85 },
      { subject: 'Stability', A: 75 }, { subject: 'Learning', A: 95 },
    ],
    insights: [
      '⚡ React + TypeScript is the gold standard for 2026 hiring',
      '🌐 Next.js skills add ₹2-4 LPA premium over plain React devs',
      '🎨 UI/UX familiarity (Figma) boosts job applications by 35%',
      '📱 Mobile-first performance & Core Web Vitals are key interview topics',
    ],
    recentJobs: [],
  },
  'Full-Stack Developer': {
    avgSalary: '₹10.2 LPA',
    medianSalary: '₹8.8 LPA',
    topSalary: '₹28 LPA',
    demandScore: 94,
    yoyGrowth: '+24%',
    openings: '68,000+',
    remotePercent: '68%',
    salaryTrend: [
      { year: '2021', salary: 7.5 }, { year: '2022', salary: 8.8 },
      { year: '2023', salary: 10.2 }, { year: '2024', salary: 12.0 },
      { year: '2025', salary: 14.5 }, { year: '2026', salary: 17.0 },
    ],
    topSkills: [
      { skill: 'React + Node.js', demand: 94 }, { skill: 'TypeScript', demand: 88 },
      { skill: 'PostgreSQL', demand: 82 }, { skill: 'Docker', demand: 78 },
      { skill: 'GraphQL', demand: 72 }, { skill: 'AWS', demand: 70 },
    ],
    topCompanies: [
      { name: 'Stripe', rating: 4.8, openings: 200, logo: 'ST', officialDomain: 'stripe.com', careersUrl: 'https://stripe.com/jobs', verified: true },
      { name: 'Shopify', rating: 4.6, openings: 310, logo: 'SH', officialDomain: 'shopify.com', careersUrl: 'https://www.shopify.com/careers', verified: true },
      { name: 'Groww', rating: 4.5, openings: 145, logo: 'GR', officialDomain: 'groww.in', careersUrl: 'https://groww.in/careers', verified: true },
      { name: 'Meesho', rating: 4.3, openings: 180, logo: 'MS', officialDomain: 'meesho.io', careersUrl: 'https://www.meesho.io/jobs', verified: true },
      { name: 'Unacademy', rating: 4.0, openings: 120, logo: 'UN', officialDomain: 'unacademy.com', careersUrl: 'https://unacademy.com/careers', verified: true },
      { name: 'Atlassian', rating: 4.7, openings: 160, logo: 'AT', officialDomain: 'atlassian.com', careersUrl: 'https://www.atlassian.com/company/careers', verified: true },
    ],
    hotLocations: ['Bangalore', 'Remote', 'Hyderabad', 'Mumbai', 'Delhi NCR', 'Pune'],
    radarData: [
      { subject: 'Demand', A: 94 }, { subject: 'Salary', A: 90 },
      { subject: 'Growth', A: 92 }, { subject: 'Remote', A: 80 },
      { subject: 'Stability', A: 82 }, { subject: 'Learning', A: 88 },
    ],
    insights: [
      '🚀 Full-stack roles are the most sought-after in 2026 product startups',
      '💰 T-shaped developers earn 30% more than single-layer specialists',
      '☁️ Cloud-native skills (AWS/Docker) push fresher packages higher',
      '🔧 Automated testing & CI/CD familiarity stand out in technical rounds',
    ],
    recentJobs: [],
  },
  'Data Scientist / AI Engineer': {
    avgSalary: '₹12.5 LPA',
    medianSalary: '₹10.0 LPA',
    topSalary: '₹35 LPA',
    demandScore: 97,
    yoyGrowth: '+38%',
    openings: '38,500+',
    remotePercent: '58%',
    salaryTrend: [
      { year: '2021', salary: 8.5 }, { year: '2022', salary: 10.2 },
      { year: '2023', salary: 12.8 }, { year: '2024', salary: 16.0 },
      { year: '2025', salary: 21.0 }, { year: '2026', salary: 27.0 },
    ],
    topSkills: [
      { skill: 'Python + PyTorch', demand: 97 }, { skill: 'LLMs / GenAI', demand: 95 },
      { skill: 'MLOps', demand: 88 }, { skill: 'SQL / Spark', demand: 82 },
      { skill: 'RAG Systems', demand: 80 }, { skill: 'Vector DBs', demand: 76 },
    ],
    topCompanies: [
      { name: 'Google DeepMind', rating: 4.9, openings: 180, logo: 'GD', officialDomain: 'deepmind.google', careersUrl: 'https://deepmind.google/careers/', verified: true },
      { name: 'Microsoft', rating: 4.7, openings: 250, logo: 'MS', officialDomain: 'careers.microsoft.com', careersUrl: 'https://careers.microsoft.com/', verified: true },
      { name: 'Sarvam AI', rating: 4.8, openings: 60, logo: 'SA', officialDomain: 'sarvam.ai', careersUrl: 'https://www.sarvam.ai/careers', verified: true },
      { name: 'PhonePe', rating: 4.6, openings: 210, logo: 'PP', officialDomain: 'phonepe.com', careersUrl: 'https://www.phonepe.com/careers/', verified: true },
      { name: 'Krutrim', rating: 4.4, openings: 45, logo: 'KR', officialDomain: 'olakrutrim.com', careersUrl: 'https://www.olakrutrim.com/careers', verified: true },
      { name: 'Amazon', rating: 4.4, openings: 190, logo: 'AZ', officialDomain: 'amazon.jobs', careersUrl: 'https://www.amazon.jobs/', verified: true },
    ],
    hotLocations: ['Bangalore', 'Hyderabad', 'Remote', 'Mumbai', 'Pune', 'Delhi'],
    radarData: [
      { subject: 'Demand', A: 97 }, { subject: 'Salary', A: 95 },
      { subject: 'Growth', A: 98 }, { subject: 'Remote', A: 70 },
      { subject: 'Stability', A: 72 }, { subject: 'Learning', A: 99 },
    ],
    insights: [
      '🤖 GenAI / LLM + RAG expertise commands strong early-career premiums',
      '📊 MLOps skills bridge the gap between notebooks and production APIs',
      '🚀 Deployed AI portfolio projects verify skills much better than certificates',
      '🔬 Strong SQL + Python fundamentals remain mandatory in first rounds',
    ],
    recentJobs: [],
  },
  'DevOps Engineer': {
    avgSalary: '₹9.8 LPA',
    medianSalary: '₹8.2 LPA',
    topSalary: '₹26 LPA',
    demandScore: 90,
    yoyGrowth: '+20%',
    openings: '29,000+',
    remotePercent: '65%',
    salaryTrend: [
      { year: '2021', salary: 7.0 }, { year: '2022', salary: 8.2 },
      { year: '2023', salary: 9.5 }, { year: '2024', salary: 11.2 },
      { year: '2025', salary: 13.5 }, { year: '2026', salary: 16.0 },
    ],
    topSkills: [
      { skill: 'Kubernetes', demand: 93 }, { skill: 'Terraform', demand: 88 },
      { skill: 'AWS/GCP', demand: 92 }, { skill: 'CI/CD Pipelines', demand: 85 },
      { skill: 'Prometheus/Grafana', demand: 78 }, { skill: 'Helm Charts', demand: 72 },
    ],
    topCompanies: [
      { name: 'Cloudflare', rating: 4.7, openings: 160, logo: 'CF', officialDomain: 'cloudflare.com', careersUrl: 'https://www.cloudflare.com/careers/', verified: true },
      { name: 'HashiCorp', rating: 4.6, openings: 140, logo: 'HC', officialDomain: 'hashicorp.com', careersUrl: 'https://www.hashicorp.com/careers', verified: true },
      { name: 'Palo Alto Networks', rating: 4.4, openings: 200, logo: 'PA', officialDomain: 'jobs.paloaltonetworks.com', careersUrl: 'https://jobs.paloaltonetworks.com/', verified: true },
      { name: 'Twilio', rating: 4.4, openings: 190, logo: 'TW', officialDomain: 'twilio.com', careersUrl: 'https://www.twilio.com/en-us/company/jobs', verified: true },
      { name: 'Myntra', rating: 4.2, openings: 110, logo: 'MN', officialDomain: 'careers.myntra.com', careersUrl: 'https://careers.myntra.com/', verified: true },
      { name: 'Nykaa', rating: 4.0, openings: 85, logo: 'NY', officialDomain: 'nykaa.com', careersUrl: 'https://www.nykaa.com/careers', verified: true },
    ],
    hotLocations: ['Bangalore', 'Remote', 'Hyderabad', 'Pune', 'Chennai', 'Mumbai'],
    radarData: [
      { subject: 'Demand', A: 90 }, { subject: 'Salary', A: 85 },
      { subject: 'Growth', A: 88 }, { subject: 'Remote', A: 78 },
      { subject: 'Stability', A: 88 }, { subject: 'Learning', A: 84 },
    ],
    insights: [
      '☸️ Kubernetes + Docker expertise unlocks high-demand SRE/Platform roles',
      '🔐 DevSecOps is one of the fastest-growing cloud niches',
      '🏗️ Infrastructure-as-Code (Terraform) is now standard across teams',
      '📊 Observability (Prometheus/Grafana) sets candidates apart',
    ],
    recentJobs: [],
  },
};

const CAREER_KEYS = Object.keys(CAREER_DATA);

const tagColors = {
  HOT: 'bg-red-500/15 text-red-600 dark:text-red-400 border-red-500/30',
  FEATURED: 'bg-purple-500/15 text-purple-600 dark:text-purple-400 border-purple-500/30',
  NEW: 'bg-emerald-500/15 text-emerald-600 dark:text-emerald-400 border-emerald-500/30',
};

const typeColors = {
  Remote: 'bg-blue-500/10 text-blue-600 dark:text-blue-400',
  Hybrid: 'bg-amber-500/10 text-amber-600 dark:text-amber-400',
  'Full Time': 'bg-emerald-500/10 text-emerald-600 dark:text-emerald-400',
  Onsite: 'bg-gray-500/10 text-gray-600 dark:text-gray-400',
};

export default function JobMarket() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const defaultCareer = user?.profile?.targetCareer || 'Java Backend Developer';
  const [selectedCareer, setSelectedCareer] = useState(
    CAREER_KEYS.includes(defaultCareer) ? defaultCareer : 'Java Backend Developer'
  );
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [applyModeFilter, setApplyModeFilter] = useState('ALL'); // ALL | DIRECT | OFFICIAL
  const [startupOnly, setStartupOnly] = useState(false);
  const [latestOnly, setLatestOnly] = useState(false);
  const [fresherOnly, setFresherOnly] = useState(false);
  const [portalFilter, setPortalFilter] = useState('ALL'); // ALL | STARTUP | LATEST | FRESHER | REMOTE
  const [lastUpdated, setLastUpdated] = useState(new Date());
  const [refreshing, setRefreshing] = useState(false);
  const [activeTab, setActiveTab] = useState('overview'); // overview | jobs | portals | skills | companies | saved
  const [liveMarket, setLiveMarket] = useState(null);
  const [savedJobs, setSavedJobs] = useState([]);
  const [resumes, setResumes] = useState([]);
  const [notice, setNotice] = useState('');

  // Direct Apply Modal State
  const [applyModalJob, setApplyModalJob] = useState(null);
  const [selectedResumeId, setSelectedResumeId] = useState('');
  const [uploadFile, setUploadFile] = useState(null);
  const [coverNote, setCoverNote] = useState('');
  const [portfolioUrl, setPortfolioUrl] = useState('');
  const [applying, setApplying] = useState(false);
  const [applyError, setApplyError] = useState('');
  const [applyReceipt, setApplyReceipt] = useState(null);

  const data = CAREER_DATA[selectedCareer];

  const fetchMarketAndSaved = async (careerName) => {
    try {
      const [mktRes, savedRes, resList] = await Promise.allSettled([
        api.get(`/api/job-market?career=${encodeURIComponent(careerName)}`),
        api.get('/api/job-market/saved'),
        api.get('/api/resumes'),
      ]);
      if (mktRes.status === 'fulfilled') {
        setLiveMarket(mktRes.value.data);
        const ghUrl = mktRes.value.data?.studentProfileSummary?.githubUrl || '';
        if (ghUrl) setPortfolioUrl((p) => p || ghUrl);
      }
      if (savedRes.status === 'fulfilled') setSavedJobs(savedRes.value.data || []);
      if (resList.status === 'fulfilled') {
        const list = resList.value.data || [];
        setResumes(list);
        if (list.length > 0) setSelectedResumeId(String(list[0].id));
      }
    } catch {}
  };

  useEffect(() => {
    fetchMarketAndSaved(selectedCareer);
  }, [selectedCareer]);

  const handleRefresh = async () => {
    setRefreshing(true);
    await fetchMarketAndSaved(selectedCareer);
    setLastUpdated(new Date());
    setRefreshing(false);
  };

  const openDirectApplyModal = (job) => {
    setApplyModalJob(job);
    setUploadFile(null);
    setApplyError('');
    setApplyReceipt(null);
    const gh = liveMarket?.studentProfileSummary?.githubUrl || '';
    if (gh) setPortfolioUrl(gh);
    const matched = (job.matchedSkills || []).join(', ');
    setCoverNote(
      `Hi ${job.company} Hiring Team,\n\nI am excited to apply for the ${job.title} role. My background in ${matched || selectedCareer} aligns closely with your engineering requirements, and I have attached my latest resume for review.`
    );
  };

  const handleDirectApplySubmit = async (e) => {
    e.preventDefault();
    if (!applyModalJob) return;

    if (!uploadFile && !selectedResumeId) {
      setApplyError('Please upload a PDF resume or select one of your saved resumes.');
      return;
    }

    setApplying(true);
    setApplyError('');

    try {
      const formData = new FormData();
      formData.append('title', applyModalJob.title);
      formData.append('company', applyModalJob.company);
      formData.append('salary', applyModalJob.salary || '');
      formData.append('jobType', applyModalJob.type || 'Full Time');
      formData.append('careerRole', selectedCareer);
      formData.append('matchScore', String(applyModalJob.fitScore ?? liveMarket?.overallSkillFit ?? 75));
      formData.append('requiredSkills', (applyModalJob.requiredSkills || []).join(', '));
      formData.append('officialDomain', applyModalJob.officialDomain || '');
      formData.append('applyUrl', applyModalJob.applyUrl || '');
      formData.append('applyMode', 'DIRECT_IN_APP');
      if (coverNote.trim()) formData.append('coverNote', coverNote.trim());
      if (portfolioUrl.trim()) formData.append('portfolioUrl', portfolioUrl.trim());
      if (uploadFile) {
        formData.append('file', uploadFile);
      } else if (selectedResumeId) {
        formData.append('resumeId', selectedResumeId);
      }

      const res = await api.post('/api/job-market/apply', formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      });

      setApplyReceipt(res.data);
      window.dispatchEvent(new Event('notifications-updated'));
      setNotice(`Application tracked for ${applyModalJob.title} @ ${applyModalJob.company} (Ref: ${res.data.applicationRef}) — open official portal to submit externally!`);
      await fetchMarketAndSaved(selectedCareer);
    } catch (err) {
      setApplyError(err.response?.data?.message || 'Failed to submit application. Ensure your resume is a valid PDF under 10MB.');
    } finally {
      setApplying(false);
    }
  };

  const handleExternalCompanyApply = async (job) => {
    if (job.applyUrl) {
      window.open(job.applyUrl, '_blank', 'noopener,noreferrer');
    }
    try {
      await api.post('/api/job-market/saved', {
        title: job.title,
        company: job.company,
        salary: job.salary,
        jobType: job.type,
        careerRole: selectedCareer,
        status: 'APPLIED',
        matchScore: job.fitScore ?? liveMarket?.overallSkillFit ?? 75,
        requiredSkills: (job.requiredSkills || []).join(', '),
        officialDomain: job.officialDomain || '',
        applyUrl: job.applyUrl || '',
        applyMode: 'OFFICIAL_WEBSITE',
        notes: 'Redirected to official company careers portal: ' + (job.officialDomain || job.applyUrl),
      });
      setNotice(`Opened official ${job.company} careers site (${job.officialDomain}) and logged your application!`);
      const savedRes = await api.get('/api/job-market/saved').catch(() => null);
      if (savedRes?.data) setSavedJobs(savedRes.data);
    } catch {}
  };

  const handleTrackJob = async (job, status = 'SAVED') => {
    try {
      const res = await api.post('/api/job-market/saved', {
        title: job.title,
        company: job.company,
        salary: job.salary,
        jobType: job.type,
        careerRole: selectedCareer,
        status,
        matchScore: job.fitScore ?? liveMarket?.overallSkillFit ?? 75,
        requiredSkills: (job.requiredSkills || []).join(', '),
        officialDomain: job.officialDomain || '',
        applyUrl: job.applyUrl || '',
        applyMode: job.directApplySupported ? 'DIRECT_IN_APP' : 'OFFICIAL_WEBSITE',
      });
      setNotice(`${status === 'APPLIED' ? 'Marked as Applied' : 'Saved'} — ${job.title} @ ${job.company}`);
      const savedRes = await api.get('/api/job-market/saved').catch(() => null);
      if (savedRes?.data) setSavedJobs(savedRes.data);
      else setSavedJobs(prev => [res.data, ...prev.filter(x => x.id !== res.data.id)]);
    } catch {}
  };

  const handleUpdateSavedStatus = async (id, status) => {
    try {
      const res = await api.patch(`/api/job-market/saved/${id}`, { status });
      setSavedJobs(prev => prev.map(j => j.id === id ? res.data : j));
    } catch {}
  };

  const handleDeleteSaved = async (id) => {
    try {
      await api.delete(`/api/job-market/saved/${id}`);
      setSavedJobs(prev => prev.filter(j => j.id !== id));
    } catch {}
  };

  const handleGenerateCoverLetter = (job) => {
    navigate('/cover-letter', {
      state: {
        jobTitle: job.title,
        company: job.company,
        skills: (job.requiredSkills || []).join(', '),
      },
    });
  };

  const mergedJobs = liveMarket?.recentJobs?.length ? liveMarket.recentJobs : data.recentJobs;
  const mergedSkills = liveMarket?.topSkills?.length ? liveMarket.topSkills : data.topSkills;
  const mergedCompanies = liveMarket?.topCompanies?.length ? liveMarket.topCompanies : data.topCompanies;
  const trustedPortals = liveMarket?.trustedPortals || [];
  const profileSummary = liveMarket?.studentProfileSummary;

  const filteredJobs = mergedJobs.filter((j) => {
    const matchesSearch =
      j.title.toLowerCase().includes(searchQuery.toLowerCase()) ||
      j.company.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesType = typeFilter === 'ALL' || j.type === typeFilter;
    const matchesMode =
      applyModeFilter === 'ALL' ||
      (applyModeFilter === 'DIRECT' && j.directApplySupported) ||
      (applyModeFilter === 'OFFICIAL' && !j.directApplySupported);
    const matchesStartup = !startupOnly || j.isStartup;
    const matchesLatest = !latestOnly || (j.daysAgo !== undefined && j.daysAgo <= 1);
    const matchesFresher = !fresherOnly || (j.experienceLevel && (j.experienceLevel.includes('Fresher') || j.experienceLevel.includes('0-2')));
    return matchesSearch && matchesType && matchesMode && matchesStartup && matchesLatest && matchesFresher;
  });

  const filteredPortals = trustedPortals.filter((p) => portalFilter === 'ALL' || p.badge === portalFilter);

  const renderJobCard = (job, i) => {
    const tracked = savedJobs.find(s => s.title === job.title && s.company === job.company);
    return (
      <div key={i} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-blue-400 dark:hover:border-blue-500 p-5 rounded-2xl shadow-sm transition-all hover:shadow-md">
        <div className="flex flex-col lg:flex-row lg:items-start justify-between gap-4">
          <div className="flex-1 space-y-2">
            <div className="flex items-center gap-2 flex-wrap">
              <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">{job.title}</h3>
              {job.verified && (
                <span className="inline-flex items-center gap-1 text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-emerald-50 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800">
                  <ShieldCheck className="w-3 h-3" /> Verified: {job.officialDomain}
                </span>
              )}
              {job.isStartup && (
                <span className="inline-flex items-center gap-1 text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-orange-50 dark:bg-orange-950/50 text-orange-700 dark:text-orange-300 border border-orange-200 dark:border-orange-800">
                  <Rocket className="w-3 h-3" /> {job.companyStage || 'Startup'}
                </span>
              )}
              {job.tag && (
                <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${tagColors[job.tag]}`}>
                  {job.tag}
                </span>
              )}
              {job.recommendedForProfile && (
                <span className="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-indigo-50 dark:bg-indigo-950/50 text-indigo-700 dark:text-indigo-300 border border-indigo-200 dark:border-indigo-800">
                  ★ Profile Match
                </span>
              )}
              {job.fitScore !== undefined && (
                <span className={`text-[10px] font-extrabold px-2 py-0.5 rounded-full ${
                  job.fitScore >= 60
                    ? 'bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300'
                    : 'bg-amber-100 dark:bg-amber-950/50 text-amber-700 dark:text-amber-300'
                }`}>
                  {job.fitScore}% Skill Fit
                </span>
              )}
              {tracked && (
                <span className="text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-blue-600 text-white">
                  {tracked.status}{tracked.applicationRef ? ` • ${tracked.applicationRef}` : ''}
                </span>
              )}
            </div>

            <div className="flex items-center gap-3 flex-wrap">
              <span className="flex items-center gap-1 text-xs font-semibold text-gray-700 dark:text-gray-300">
                <Building2 className="w-3.5 h-3.5 text-gray-400" /> {job.company}
              </span>
              <span className="flex items-center gap-1 text-xs font-bold text-emerald-600 dark:text-emerald-400">
                <DollarSign className="w-3 h-3" /> {job.salary}
              </span>
              {job.experienceLevel && (
                <span className="text-[11px] font-bold px-2.5 py-0.5 rounded-full bg-purple-50 dark:bg-purple-950/40 text-purple-700 dark:text-purple-300">
                  {job.experienceLevel}
                </span>
              )}
              <span className={`text-[11px] font-semibold px-2.5 py-0.5 rounded-full ${typeColors[job.type] || 'bg-gray-500/10 text-gray-400'}`}>
                {job.type}
              </span>
              <span className={`text-[10px] font-bold px-2.5 py-0.5 rounded-full ${
                job.directApplySupported
                  ? 'bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300'
                  : 'bg-slate-100 dark:bg-slate-700 text-slate-700 dark:text-slate-200'
              }`}>
                {job.directApplySupported ? '⚡ Direct Apply + Resume' : '🌐 Official Company Portal'}
              </span>
              <span className="flex items-center gap-1 text-[11px] text-gray-400">
                <Clock className="w-3 h-3" /> {job.daysAgo === 0 ? 'Today' : `${job.daysAgo}d ago`}
              </span>
            </div>

            {(job.matchedSkills?.length > 0 || job.missingSkills?.length > 0) && (
              <div className="flex flex-wrap gap-1.5 pt-0.5">
                {(job.matchedSkills || []).map((sk, idx) => (
                  <span key={`m-${idx}`} className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-emerald-50 dark:bg-emerald-950/30 text-emerald-700 dark:text-emerald-300">✓ {sk}</span>
                ))}
                {(job.missingSkills || []).map((sk, idx) => (
                  <span key={`g-${idx}`} className="text-[10px] font-bold px-2 py-0.5 rounded-md bg-amber-50 dark:bg-amber-950/30 text-amber-700 dark:text-amber-300">Gap: {sk}</span>
                ))}
              </div>
            )}
          </div>

          <div className="flex items-center gap-2 shrink-0 flex-wrap">
            <button
              type="button"
              onClick={() => handleTrackJob(job, 'SAVED')}
              className="flex items-center gap-1 px-3 py-2 bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-700 dark:text-gray-200 text-xs font-bold rounded-xl transition-all"
            >
              <Bookmark className="w-3.5 h-3.5" /> Save
            </button>
            <button
              type="button"
              onClick={() => handleGenerateCoverLetter(job)}
              className="flex items-center gap-1 px-3 py-2 bg-purple-50 dark:bg-purple-950/40 hover:bg-purple-100 text-purple-700 dark:text-purple-300 border border-purple-200 dark:border-purple-800 text-xs font-bold rounded-xl transition-all"
            >
              <PenLine className="w-3.5 h-3.5" /> Cover Letter
            </button>

            {job.directApplySupported ? (
              <>
                <button
                  type="button"
                  onClick={() => openDirectApplyModal(job)}
                  className="flex items-center gap-1.5 px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-extrabold rounded-xl transition-all shadow-sm"
                >
                  <Upload className="w-3.5 h-3.5" />
                  {tracked?.status === 'APPLIED' ? 'Update Application' : 'Direct Apply + Resume'}
                </button>
                {job.applyUrl && (
                  <a
                    href={job.applyUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    title={`Official portal: ${job.officialDomain}`}
                    className="flex items-center gap-1 px-3 py-2 border border-gray-200 dark:border-gray-700 hover:border-blue-400 text-gray-700 dark:text-gray-200 text-xs font-bold rounded-xl transition-all"
                  >
                    Official Site <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                )}
              </>
            ) : (
              <button
                type="button"
                onClick={() => handleExternalCompanyApply(job)}
                className="flex items-center gap-1.5 px-4 py-2 bg-blue-600 hover:bg-blue-700 text-white text-xs font-extrabold rounded-xl transition-all shadow-sm"
              >
                Apply on {job.company} Site <ExternalLink className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
        </div>
      </div>
    );
  };

  return (
    <div className="space-y-6 max-w-[1400px] mx-auto pb-10">

      {/* ── HEADER ── */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4 border-b border-gray-200 dark:border-gray-700 pb-5">
        <div>
          <div className="flex items-center gap-2 flex-wrap">
            <span className="text-[11px] font-mono font-bold uppercase tracking-widest text-blue-600 dark:text-blue-400 bg-blue-50 dark:bg-blue-950/60 border border-blue-200 dark:border-blue-800 px-3 py-1 rounded-full">
              SKILLFORGE AI • JOB MARKET INTELLIGENCE
            </span>
            <span className="inline-flex items-center gap-1 text-[11px] font-bold text-emerald-700 dark:text-emerald-300 bg-emerald-50 dark:bg-emerald-950/50 border border-emerald-200 dark:border-emerald-800 px-3 py-1 rounded-full">
              <ShieldCheck className="w-3.5 h-3.5" /> Verified Official Company Portals Only
            </span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-black text-gray-900 dark:text-white tracking-tight mt-2">
            Job Market Intelligence & Verified Apply Hub
          </h1>
          <p className="text-sm text-gray-500 dark:text-gray-400 mt-0.5">
            Profile-matched openings from verified official domains — apply directly with resume upload or jump straight to official company career portals
          </p>
        </div>
        <div className="flex items-center gap-3">
          <span className="text-xs text-gray-400 font-mono">
            Updated: {lastUpdated.toLocaleTimeString()}
          </span>
          <button
            onClick={handleRefresh}
            className={`p-2.5 rounded-xl bg-gray-100 dark:bg-gray-800 hover:bg-gray-200 dark:hover:bg-gray-700 transition-all ${refreshing ? 'animate-spin' : ''}`}
            title="Refresh live skill match & jobs"
          >
            <RefreshCw className="w-4 h-4 text-gray-600 dark:text-gray-300" />
          </button>
        </div>
      </div>

      {/* ── STUDENT PROFILE & ANTI-FAKE TRUST BAR ── */}
      {profileSummary && (
        <div className="bg-gradient-to-r from-slate-900 via-indigo-950 to-slate-900 text-white rounded-2xl p-4 border border-indigo-500/20 flex flex-col lg:flex-row lg:items-center justify-between gap-3 shadow-md">
          <div className="flex items-center gap-3">
            <div className="p-2.5 rounded-xl bg-indigo-500/20 border border-indigo-400/30">
              <GraduationCap className="w-5 h-5 text-indigo-300" />
            </div>
            <div>
              <div className="text-xs font-extrabold flex items-center gap-2 flex-wrap">
                <span>Matched for {profileSummary.name}</span>
                <span className="px-2 py-0.5 rounded-full bg-white/10 text-[10px] font-bold">
                  {profileSummary.degree} • Year {profileSummary.year} • {profileSummary.targetCareer}
                </span>
              </div>
              <p className="text-[11px] text-slate-300 mt-0.5">
                {liveMarket?.studentSkillCount > 0
                  ? `${liveMarket.studentSkillCount} verified skills detected from your Profile, Resume & GitHub • ${profileSummary.resumeCount} resume(s) ready to attach.`
                  : 'No skills detected yet — upload your resume or sync GitHub to unlock accurate job fit %.'}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2 flex-wrap shrink-0">
            {liveMarket?.studentSkillCount === 0 && (
              <>
                <button
                  type="button"
                  onClick={() => navigate('/resume-analyzer')}
                  className="px-3 py-1.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-bold rounded-xl"
                >
                  Upload Resume
                </button>
                <button
                  type="button"
                  onClick={() => navigate('/github-analyzer')}
                  className="px-3 py-1.5 bg-white/10 hover:bg-white/20 text-white text-xs font-bold rounded-xl border border-white/20"
                >
                  Sync GitHub
                </button>
              </>
            )}
            <button
              type="button"
              onClick={() => setActiveTab('jobs')}
              className="px-3.5 py-1.5 bg-emerald-500 hover:bg-emerald-600 text-white text-xs font-extrabold rounded-xl flex items-center gap-1.5"
            >
              <Briefcase className="w-3.5 h-3.5" /> Apply to Matched Jobs
            </button>
          </div>
        </div>
      )}

      {/* ── CAREER SELECTOR ── */}
      <div className="flex flex-wrap gap-2">
        {CAREER_KEYS.map((career) => (
          <button
            key={career}
            onClick={() => setSelectedCareer(career)}
            className={`px-4 py-2 text-xs font-bold rounded-xl border transition-all ${
              selectedCareer === career
                ? 'bg-blue-600 text-white border-blue-600 shadow-lg shadow-blue-500/20'
                : 'bg-white dark:bg-gray-800 text-gray-600 dark:text-gray-300 border-gray-200 dark:border-gray-700 hover:border-blue-400'
            }`}
          >
            {career}
            {career === defaultCareer && (
              <span className="ml-1.5 text-[9px] bg-emerald-400/20 text-emerald-300 px-1.5 rounded font-mono">YOUR PATH</span>
            )}
          </button>
        ))}
      </div>

      {/* ── HERO STATS ── */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        {[
          { label: 'Avg. Package', value: data.avgSalary, sub: 'India median', icon: DollarSign, bg: 'from-emerald-500 to-teal-600' },
          { label: 'Active Openings', value: data.openings, sub: `${data.yoyGrowth} YoY growth`, icon: Briefcase, bg: 'from-blue-500 to-indigo-600' },
          { label: 'Demand Score', value: `${data.demandScore}/100`, sub: 'Industry demand index', icon: TrendingUp, bg: 'from-purple-500 to-violet-600' },
          { label: 'Remote Friendly', value: data.remotePercent, sub: 'Jobs offering remote', icon: Globe, bg: 'from-amber-500 to-orange-600' },
        ].map((stat, i) => {
          const Icon = stat.icon;
          return (
            <div key={i} className="relative overflow-hidden bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl p-5 shadow-sm hover:shadow-md transition-shadow">
              <div className={`absolute top-0 right-0 w-24 h-24 bg-gradient-to-br ${stat.bg} opacity-5 rounded-bl-full`} />
              <div className={`inline-flex p-2 rounded-xl bg-gradient-to-br ${stat.bg} mb-3`}>
                <Icon className="w-4 h-4 text-white" />
              </div>
              <div className="text-2xl font-black text-gray-900 dark:text-white">{stat.value}</div>
              <div className="text-xs font-bold text-gray-600 dark:text-gray-300 mt-0.5">{stat.label}</div>
              <div className="text-[11px] text-gray-400 mt-0.5">{stat.sub}</div>
            </div>
          );
        })}
      </div>

      {/* ── TAB NAVIGATION ── */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex flex-wrap bg-gray-100 dark:bg-gray-800/80 p-1.5 rounded-xl border border-gray-200 dark:border-gray-700 gap-1 w-fit">
          {['overview', 'jobs', 'portals', 'skills', 'companies', 'saved'].map((tab) => (
            <button
              key={tab}
              onClick={() => setActiveTab(tab)}
              className={`px-4 py-2 text-xs font-bold rounded-lg capitalize transition-all ${
                activeTab === tab
                  ? 'bg-white dark:bg-gray-700 text-gray-900 dark:text-white shadow-sm'
                  : 'text-gray-500 dark:text-gray-400 hover:text-gray-700 dark:hover:text-gray-200'
              }`}
            >
              {tab === 'overview'
                ? '📊 Overview'
                : tab === 'jobs'
                ? `💼 Verified Jobs (${mergedJobs.length})`
                : tab === 'portals'
                ? `🚀 Startup & Job Portals (${trustedPortals.length || 12})`
                : tab === 'skills'
                ? '⚡ Skills Demand'
                : tab === 'companies'
                ? '🏢 Trusted Companies'
                : `📌 Saved & Applied (${savedJobs.length})`}
            </button>
          ))}
        </div>

        {liveMarket && (
          <div className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-emerald-50 dark:bg-emerald-950/30 border border-emerald-200 dark:border-emerald-800 text-xs font-bold text-emerald-700 dark:text-emerald-300">
            <CheckCircle2 className="w-4 h-4" />
            Your Skill Fit for {selectedCareer}: <span className="font-black">{liveMarket.overallSkillFit ?? 0}%</span>
          </div>
        )}
      </div>

      {notice && (
        <div className="bg-emerald-50 dark:bg-emerald-950/20 border border-emerald-200 dark:border-emerald-800 px-4 py-2.5 rounded-xl text-xs font-semibold text-emerald-700 dark:text-emerald-300 flex items-center justify-between gap-2">
          <span>{notice}</span>
          <button type="button" onClick={() => setNotice('')} className="text-emerald-600 hover:opacity-75"><X className="w-4 h-4" /></button>
        </div>
      )}

      {/* ── TAB: OVERVIEW ── */}
      {activeTab === 'overview' && (
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

          {/* Salary Trend Chart */}
          <div className="lg:col-span-2 bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-sm">
            <div className="flex items-center justify-between mb-4">
              <div>
                <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                  <BarChart2 className="w-5 h-5 text-blue-600" /> Salary Growth Trajectory
                </h3>
                <p className="text-xs text-gray-500 dark:text-gray-400 mt-0.5">2021–2026 average salary trend (LPA)</p>
              </div>
              <div className="text-right">
                <div className="text-xl font-black text-emerald-600">{data.yoyGrowth}</div>
                <div className="text-xs text-gray-400">YoY Growth</div>
              </div>
            </div>
            <div className="h-52">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={data.salaryTrend} barSize={32}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#374151" opacity={0.15} />
                  <XAxis dataKey="year" stroke="#9CA3AF" fontSize={10} tickLine={false} />
                  <YAxis stroke="#9CA3AF" fontSize={10} tickLine={false} tickFormatter={(v) => `₹${v}L`} />
                  <Tooltip formatter={(v) => [`₹${v} LPA`, 'Avg Salary']} contentStyle={{ background: '#1F2937', border: '1px solid #374151', borderRadius: '8px', fontSize: '11px', color: '#fff' }} />
                  <Bar dataKey="salary" fill="#3B82F6" radius={[6, 6, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>

          {/* Radar + Hot Locations */}
          <div className="space-y-4">
            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
              <h3 className="text-sm font-extrabold text-gray-900 dark:text-white mb-3 flex items-center gap-2">
                <Award className="w-4 h-4 text-purple-600" /> Career Attractiveness Score
              </h3>
              <div className="h-44">
                <ResponsiveContainer width="100%" height="100%">
                  <RadarChart data={data.radarData}>
                    <PolarGrid stroke="#374151" opacity={0.3} />
                    <PolarAngleAxis dataKey="subject" stroke="#9CA3AF" fontSize={9} />
                    <Radar dataKey="A" stroke="#3B82F6" fill="#3B82F6" fillOpacity={0.25} strokeWidth={2} />
                  </RadarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
              <h3 className="text-sm font-extrabold text-gray-900 dark:text-white mb-3 flex items-center gap-2">
                <MapPin className="w-4 h-4 text-red-500" /> Hot Hiring Locations
              </h3>
              <div className="flex flex-wrap gap-2">
                {data.hotLocations.map((loc, i) => (
                  <span key={i} className={`text-xs px-3 py-1.5 rounded-full font-semibold border ${i === 0 ? 'bg-red-50 dark:bg-red-950/30 border-red-200 dark:border-red-800 text-red-700 dark:text-red-300' : 'bg-gray-50 dark:bg-gray-900 border-gray-200 dark:border-gray-700 text-gray-700 dark:text-gray-300'}`}>
                    {i === 0 && '🔥 '}{loc}
                  </span>
                ))}
              </div>
            </div>
          </div>

          {/* Top Verified Opportunities For Your Profile */}
          {mergedJobs.length > 0 && (
            <div className="lg:col-span-3 space-y-3">
              <div className="flex items-center justify-between">
                <h3 className="text-base font-extrabold text-gray-900 dark:text-white flex items-center gap-2">
                  <ShieldCheck className="w-5 h-5 text-emerald-600" /> Top Verified Openings Ranked For Your Profile
                </h3>
                <button
                  type="button"
                  onClick={() => setActiveTab('jobs')}
                  className="text-xs font-bold text-blue-600 hover:underline flex items-center gap-1"
                >
                  View All {mergedJobs.length} Openings <ChevronRight className="w-3.5 h-3.5" />
                </button>
              </div>
              <div className="space-y-3">
                {mergedJobs.slice(0, 3).map((job, idx) => renderJobCard(job, idx))}
              </div>
            </div>
          )}

          {/* AI Insights */}
          <div className="lg:col-span-3 bg-gradient-to-r from-indigo-950 via-blue-950 to-slate-900 border border-blue-900/50 p-6 rounded-2xl shadow-xl">
            <div className="flex items-center gap-2 mb-4">
              <Sparkles className="w-5 h-5 text-yellow-400 fill-yellow-400" />
              <h3 className="text-sm font-extrabold text-white">AI Market Intelligence Insights for {selectedCareer}</h3>
            </div>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
              {data.insights.map((insight, i) => (
                <div key={i} className="flex items-start gap-3 bg-white/5 backdrop-blur-sm border border-white/10 p-3.5 rounded-xl">
                  <p className="text-xs text-blue-100 leading-relaxed">{insight}</p>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* ── TAB: LIVE JOBS ── */}
      {activeTab === 'jobs' && (
        <div className="space-y-4">
          {/* Anti-Fake Trust Tip */}
          <div className="bg-emerald-50/70 dark:bg-emerald-950/20 border border-emerald-200 dark:border-emerald-800 rounded-xl p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-emerald-800 dark:text-emerald-200">
            <div className="flex items-center gap-2">
              <ShieldCheck className="w-4 h-4 shrink-0 text-emerald-600" />
              <span>
                <strong>Anti-Fake Guarantee:</strong> Every listing links directly to the company's verified official career domain. Direct Apply jobs let you attach/upload your PDF resume right here; external roles redirect straight to the official company website.
              </span>
            </div>
          </div>

          <div className="flex flex-wrap gap-3">
            <div className="relative flex-1 min-w-[220px]">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
              <input
                type="text"
                placeholder="Search job title or company..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="w-full pl-10 pr-4 py-2.5 text-sm bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-xl focus:ring-2 focus:ring-blue-500 focus:outline-none"
              />
            </div>

            <div className="flex gap-1 bg-gray-100 dark:bg-gray-800 p-1 rounded-xl border border-gray-200 dark:border-gray-700">
              {[
                { key: 'ALL', label: 'All Apply Modes' },
                { key: 'DIRECT', label: '⚡ Direct + Resume' },
                { key: 'OFFICIAL', label: '🌐 Official Site' },
              ].map((m) => (
                <button
                  key={m.key}
                  type="button"
                  onClick={() => setApplyModeFilter(m.key)}
                  className={`px-3 py-1.5 text-xs font-bold rounded-lg ${applyModeFilter === m.key ? 'bg-emerald-600 text-white' : 'text-gray-600 dark:text-gray-300'}`}
                >
                  {m.label}
                </button>
              ))}
            </div>

            <div className="flex gap-1 bg-gray-100 dark:bg-gray-800 p-1 rounded-xl border border-gray-200 dark:border-gray-700">
              {['ALL', 'Remote', 'Hybrid', 'Full Time', 'Onsite'].map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => setTypeFilter(t)}
                  className={`px-3 py-1.5 text-xs font-bold rounded-lg ${typeFilter === t ? 'bg-blue-600 text-white' : 'text-gray-600 dark:text-gray-300'}`}
                >
                  {t}
                </button>
              ))}
            </div>
          </div>

          {/* Quick Startup / Latest / Fresher Pills */}
          <div className="flex flex-wrap items-center justify-between gap-2">
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => setStartupOnly(!startupOnly)}
                className={`px-3 py-1.5 rounded-xl text-xs font-bold border transition-all flex items-center gap-1.5 ${
                  startupOnly
                    ? 'bg-orange-600 text-white border-orange-600 shadow-sm'
                    : 'bg-white dark:bg-gray-800 text-gray-700 dark:text-gray-300 border-gray-200 dark:border-gray-700 hover:border-orange-400'
                }`}
              >
                <Rocket className="w-3.5 h-3.5" /> Startup Jobs Only
              </button>
              <button
                type="button"
                onClick={() => setLatestOnly(!latestOnly)}
                className={`px-3 py-1.5 rounded-xl text-xs font-bold border transition-all ${
                  latestOnly
                    ? 'bg-indigo-600 text-white border-indigo-600 shadow-sm'
                    : 'bg-white dark:bg-gray-800 text-gray-700 dark:text-gray-300 border-gray-200 dark:border-gray-700 hover:border-indigo-400'
                }`}
              >
                🆕 Latest (Today / 24h)
              </button>
              <button
                type="button"
                onClick={() => setFresherOnly(!fresherOnly)}
                className={`px-3 py-1.5 rounded-xl text-xs font-bold border transition-all ${
                  fresherOnly
                    ? 'bg-purple-600 text-white border-purple-600 shadow-sm'
                    : 'bg-white dark:bg-gray-800 text-gray-700 dark:text-gray-300 border-gray-200 dark:border-gray-700 hover:border-purple-400'
                }`}
              >
                🎓 Fresher / Intern / 0–2 Yrs
              </button>
            </div>
            <button
              type="button"
              onClick={() => setActiveTab('portals')}
              className="text-xs font-extrabold text-indigo-600 dark:text-indigo-400 hover:underline flex items-center gap-1"
            >
              Explore 12+ Startup & Latest Job Portals <ExternalLink className="w-3.5 h-3.5" />
            </button>
          </div>

          <div className="space-y-3">
            {filteredJobs.map((job, i) => renderJobCard(job, i))}
          </div>
          {filteredJobs.length === 0 && (
            <div className="text-center py-12 text-gray-400">
              <Briefcase className="w-10 h-10 mx-auto mb-2 opacity-30" />
              <p className="text-sm">No jobs match your filters.</p>
            </div>
          )}
        </div>
      )}

      {/* ── TAB: TRUSTED STARTUP & LATEST JOB PORTALS ── */}
      {activeTab === 'portals' && (
        <div className="space-y-5">
          <div className="bg-gradient-to-r from-orange-950 via-indigo-950 to-slate-900 text-white p-5 rounded-2xl border border-orange-500/20 flex flex-col md:flex-row md:items-center justify-between gap-4">
            <div>
              <div className="flex items-center gap-2">
                <Rocket className="w-5 h-5 text-orange-400" />
                <h2 className="text-base font-black">Verified Startup & Latest Job Portals ({selectedCareer})</h2>
              </div>
              <p className="text-xs text-slate-300 mt-1">
                Direct, trusted official links for applying to YC startups, Indian unicorns, remote startups, internships, and jobs posted in the last 24 hours.
              </p>
            </div>
            <div className="flex flex-wrap gap-1.5 shrink-0">
              {[
                { key: 'ALL', label: 'All Portals' },
                { key: 'STARTUP', label: '🚀 Startups' },
                { key: 'LATEST', label: '🆕 Latest 24h' },
                { key: 'FRESHER', label: '🎓 Fresher/Intern' },
                { key: 'REMOTE', label: '🌍 Remote' },
              ].map((f) => (
                <button
                  key={f.key}
                  type="button"
                  onClick={() => setPortalFilter(f.key)}
                  className={`px-3 py-1.5 rounded-xl text-xs font-bold transition-all ${
                    portalFilter === f.key ? 'bg-orange-500 text-white' : 'bg-white/10 text-slate-200 hover:bg-white/20'
                  }`}
                >
                  {f.label}
                </button>
              ))}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {filteredPortals.map((portal, i) => (
              <div key={i} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-orange-400 p-5 rounded-2xl shadow-sm flex flex-col justify-between gap-4 transition-all hover:shadow-md">
                <div className="space-y-2">
                  <div className="flex items-center justify-between gap-2">
                    <span className="inline-flex items-center gap-1 text-[10px] font-extrabold px-2 py-0.5 rounded-full bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800">
                      <ShieldCheck className="w-3 h-3" /> {portal.domain}
                    </span>
                    <span className={`text-[10px] font-extrabold px-2 py-0.5 rounded-full ${
                      portal.badge === 'STARTUP'
                        ? 'bg-orange-100 text-orange-700 dark:bg-orange-950/40 dark:text-orange-300'
                        : portal.badge === 'LATEST'
                        ? 'bg-blue-100 text-blue-700 dark:bg-blue-950/40 dark:text-blue-300'
                        : portal.badge === 'FRESHER'
                        ? 'bg-purple-100 text-purple-700 dark:bg-purple-950/40 dark:text-purple-300'
                        : 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-300'
                    }`}>
                      {portal.category}
                    </span>
                  </div>
                  <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">{portal.name}</h3>
                  <p className="text-xs text-gray-600 dark:text-gray-400 leading-relaxed">{portal.description}</p>
                </div>

                <a
                  href={portal.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 text-white text-xs font-extrabold rounded-xl flex items-center justify-center gap-1.5 transition-colors shadow-sm"
                >
                  Open {portal.name} & Apply <ExternalLink className="w-3.5 h-3.5" />
                </a>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* ── TAB: SKILLS DEMAND ── */}
      {activeTab === 'skills' && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-6 rounded-2xl shadow-sm">
            <h3 className="text-base font-extrabold text-gray-900 dark:text-white mb-5 flex items-center gap-2">
              <Zap className="w-5 h-5 text-yellow-500" /> Top Skills by Demand %
            </h3>
            <div className="space-y-4">
              {mergedSkills.map((s, i) => (
                <div key={i}>
                  <div className="flex justify-between text-xs font-semibold mb-1">
                    <span className="text-gray-700 dark:text-gray-200 flex items-center gap-1.5">
                      {s.skill}
                      {s.hasSkill !== undefined && (
                        <span className={`text-[9px] font-bold px-1.5 py-0.5 rounded ${s.hasSkill ? 'bg-emerald-100 text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-300' : 'bg-amber-100 text-amber-700 dark:bg-amber-950/40 dark:text-amber-300'}`}>
                          {s.hasSkill ? '✓ Verified' : 'Gap'}
                        </span>
                      )}
                    </span>
                    <span className="text-blue-600 font-bold">{s.demand}%</span>
                  </div>
                  <div className="w-full bg-gray-100 dark:bg-gray-700 h-2.5 rounded-full overflow-hidden">
                    <div
                      className="h-full rounded-full transition-all duration-700"
                      style={{
                        width: `${s.demand}%`,
                        background: `linear-gradient(to right, #3B82F6, #6366F1)`,
                      }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="space-y-4">
            <div className="bg-gradient-to-br from-blue-600 to-indigo-700 text-white p-6 rounded-2xl shadow-xl">
              <h3 className="text-sm font-bold mb-1 opacity-80">Top Salary Package</h3>
              <div className="text-4xl font-black">{data.topSalary}</div>
              <p className="text-blue-100 text-xs mt-2">For experienced {selectedCareer}s with in-demand skills</p>
              <div className="mt-4 pt-4 border-t border-white/20 flex justify-between text-xs">
                <div><div className="opacity-70">Median</div><div className="font-bold text-lg">{data.medianSalary}</div></div>
                <div><div className="opacity-70">Average</div><div className="font-bold text-lg">{data.avgSalary}</div></div>
                <div><div className="opacity-70">Growth</div><div className="font-bold text-lg text-green-300">{data.yoyGrowth}</div></div>
              </div>
            </div>

            <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm">
              <h3 className="text-sm font-extrabold text-gray-900 dark:text-white mb-3 flex items-center gap-2">
                <Star className="w-4 h-4 text-yellow-500 fill-yellow-400" /> Must-Have Skills to Learn Next
              </h3>
              <div className="flex flex-wrap gap-2">
                {mergedSkills.filter(s => s.demand >= 80).map((s, i) => (
                  <div key={i} className="flex items-center gap-1.5 bg-blue-50 dark:bg-blue-950/30 border border-blue-200 dark:border-blue-800 text-blue-700 dark:text-blue-300 text-xs px-3 py-1.5 rounded-xl font-semibold">
                    <Zap className="w-3 h-3" /> {s.skill}
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}

      {/* ── TAB: COMPANIES ── */}
      {activeTab === 'companies' && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {mergedCompanies.map((company, i) => (
            <div key={i} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 hover:border-blue-400 p-5 rounded-2xl shadow-sm transition-all hover:shadow-md space-y-4">
              <div className="flex items-center justify-between gap-3">
                <div className="flex items-center gap-3.5">
                  <div className="w-12 h-12 rounded-2xl bg-gradient-to-br from-slate-700 to-slate-900 text-white font-bold text-sm flex items-center justify-center shadow-md">
                    {company.logo}
                  </div>
                  <div>
                    <h3 className="font-extrabold text-gray-900 dark:text-white text-sm">{company.name}</h3>
                    <div className="flex items-center gap-1 mt-0.5">
                      {[...Array(5)].map((_, j) => (
                        <Star key={j} className={`w-3 h-3 ${j < Math.floor(company.rating) ? 'text-yellow-400 fill-yellow-400' : 'text-gray-300 dark:text-gray-600'}`} />
                      ))}
                      <span className="text-xs text-gray-500 ml-1">{company.rating}</span>
                    </div>
                  </div>
                </div>
                {company.officialDomain && (
                  <span className="inline-flex items-center gap-1 text-[10px] font-bold px-2 py-0.5 rounded-full bg-emerald-50 dark:bg-emerald-950/40 text-emerald-700 dark:text-emerald-300 border border-emerald-200 dark:border-emerald-800">
                    <ShieldCheck className="w-3 h-3" /> {company.officialDomain}
                  </span>
                )}
              </div>
              <div className="flex items-center justify-between text-xs pt-1 border-t border-gray-100 dark:border-gray-700">
                <div className="flex items-center gap-1.5 text-gray-500 dark:text-gray-400">
                  <Users className="w-3.5 h-3.5" />
                  <span><strong className="text-gray-900 dark:text-white">{company.openings}</strong> open roles</span>
                </div>
                <div className="flex items-center gap-3">
                  {company.careersUrl && (
                    <a
                      href={company.careersUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center gap-1 text-emerald-600 dark:text-emerald-400 font-bold hover:underline"
                    >
                      Official Site <ExternalLink className="w-3 h-3" />
                    </a>
                  )}
                  <button
                    type="button"
                    onClick={() => {
                      setSearchQuery(company.name);
                      setActiveTab('jobs');
                    }}
                    className="flex items-center gap-1 text-blue-600 dark:text-blue-400 font-bold hover:underline"
                  >
                    View Jobs <ChevronRight className="w-3.5 h-3.5" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* ── TAB: SAVED & APPLIED TRACKER ── */}
      {activeTab === 'saved' && (
        <div className="space-y-4">
          {savedJobs.length === 0 ? (
            <div className="bg-white dark:bg-gray-800 border border-dashed border-gray-300 dark:border-gray-700 rounded-2xl p-12 text-center">
              <Bookmark className="w-10 h-10 text-gray-300 dark:text-gray-600 mx-auto mb-3" />
              <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">No Saved or Applied Jobs Yet</h3>
              <p className="text-xs text-gray-500 mt-1">Go to Verified Jobs and apply directly with your resume or via the official company portal.</p>
            </div>
          ) : (
            <div className="space-y-3">
              {savedJobs.map((job) => (
                <div key={job.id} className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 p-5 rounded-2xl shadow-sm flex flex-col lg:flex-row lg:items-center justify-between gap-4">
                  <div className="space-y-1.5">
                    <div className="flex items-center gap-2 flex-wrap">
                      <h3 className="text-sm font-extrabold text-gray-900 dark:text-white">{job.title}</h3>
                      {job.applicationRef && (
                        <span className="text-[10px] font-mono font-bold px-2 py-0.5 rounded-full bg-emerald-100 dark:bg-emerald-950/50 text-emerald-700 dark:text-emerald-300">
                          {job.applicationRef}
                        </span>
                      )}
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-blue-100 dark:bg-blue-950/50 text-blue-700 dark:text-blue-300">
                        {job.matchScore || 75}% Match
                      </span>
                      <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-200">
                        {job.applyMode === 'DIRECT_IN_APP' ? 'Direct In-App' : 'Official Website'}
                      </span>
                    </div>
                    <p className="text-xs text-gray-500 dark:text-gray-400">
                      {job.company} {job.officialDomain ? `(${job.officialDomain})` : ''} • {job.salary} • {job.jobType}
                    </p>
                    {job.resumeFileName && (
                      <p className="text-[11px] font-semibold text-indigo-600 dark:text-indigo-400 flex items-center gap-1">
                        <FileText className="w-3.5 h-3.5" /> Attached Resume: {job.resumeFileName}
                      </p>
                    )}
                  </div>
                  <div className="flex items-center gap-2 flex-wrap">
                    <select
                      value={job.status}
                      onChange={(e) => handleUpdateSavedStatus(job.id, e.target.value)}
                      className="px-3 py-1.5 text-xs font-bold border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900"
                    >
                      <option value="SAVED">Saved</option>
                      <option value="APPLIED">Applied</option>
                      <option value="INTERVIEWING">Interviewing</option>
                      <option value="OFFER">Offer</option>
                    </select>
                    {job.applyUrl && (
                      <a
                        href={job.applyUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="px-3 py-1.5 bg-blue-50 dark:bg-blue-950/40 text-blue-700 dark:text-blue-300 border border-blue-200 dark:border-blue-800 rounded-xl text-xs font-bold flex items-center gap-1"
                      >
                        Official Portal <ExternalLink className="w-3 h-3" />
                      </a>
                    )}
                    <button
                      type="button"
                      onClick={() => handleGenerateCoverLetter({ title: job.title, company: job.company, requiredSkills: job.requiredSkills ? job.requiredSkills.split(',') : [] })}
                      className="px-3 py-1.5 bg-purple-50 dark:bg-purple-950/40 text-purple-700 dark:text-purple-300 border border-purple-200 dark:border-purple-800 rounded-xl text-xs font-bold"
                    >
                      Cover Letter
                    </button>
                    <button
                      type="button"
                      onClick={() => navigate('/interview-prep')}
                      className="px-3 py-1.5 bg-indigo-50 dark:bg-indigo-950/40 text-indigo-700 dark:text-indigo-300 border border-indigo-200 dark:border-indigo-800 rounded-xl text-xs font-bold flex items-center gap-1"
                    >
                      <MessageSquareText className="w-3 h-3" /> Mock Interview
                    </button>
                    <button
                      type="button"
                      onClick={() => handleDeleteSaved(job.id)}
                      className="p-2 text-gray-400 hover:text-rose-500 rounded-xl"
                      title="Remove job"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* ── DIRECT APPLY WITH RESUME UPLOAD MODAL ── */}
      {applyModalJob && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-white dark:bg-gray-800 border border-gray-200 dark:border-gray-700 rounded-2xl shadow-2xl max-w-xl w-full overflow-hidden">
            <div className="px-6 py-4 bg-gradient-to-r from-indigo-900 to-blue-900 text-white flex items-center justify-between">
              <div>
                <div className="flex items-center gap-2">
                  <ShieldCheck className="w-4 h-4 text-emerald-400" />
                  <span className="text-[10px] font-extrabold uppercase tracking-wider text-emerald-300">
                    Verified Direct Apply • {applyModalJob.officialDomain}
                  </span>
                </div>
                <h3 className="text-base font-extrabold mt-0.5">{applyModalJob.title}</h3>
                <p className="text-xs text-blue-200">{applyModalJob.company} • {applyModalJob.salary}</p>
              </div>
              <button type="button" onClick={() => setApplyModalJob(null)} className="p-1.5 rounded-lg hover:bg-white/10">
                <X className="w-5 h-5" />
              </button>
            </div>

            {applyReceipt ? (
              <div className="p-6 space-y-4 text-center">
                <div className="w-14 h-14 rounded-full bg-emerald-100 dark:bg-emerald-950/50 text-emerald-600 flex items-center justify-center mx-auto">
                  <CheckCircle2 className="w-8 h-8" />
                </div>
                <div>
                  <h4 className="text-lg font-black text-gray-900 dark:text-white">Application Saved &amp; Tracked!</h4>
                  <p className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                    Your resume is attached in SkillForge Applied Tracker (+20 XP earned &amp; in-app notification created).
                  </p>
                </div>
                <div className="bg-amber-50 dark:bg-amber-950/30 border border-amber-200 dark:border-amber-800 rounded-xl p-3 text-left text-[11px] text-amber-800 dark:text-amber-300">
                  <strong>Important:</strong> External companies do not accept third-party API submissions automatically. Click <strong>Open {applyReceipt.company} Portal</strong> below to officially submit your form on their site and receive an official company email.
                </div>
                <div className="bg-gray-50 dark:bg-gray-900 border border-gray-200 dark:border-gray-700 rounded-xl p-4 text-left text-xs space-y-2">
                  <div className="flex justify-between">
                    <span className="text-gray-500">Reference ID:</span>
                    <span className="font-mono font-bold text-emerald-600">{applyReceipt.applicationRef}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-500">Attached Resume:</span>
                    <span className="font-bold text-gray-900 dark:text-white">{applyReceipt.resumeFileName}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-gray-500">Official Domain:</span>
                    <span className="font-bold text-blue-600">{applyReceipt.officialDomain}</span>
                  </div>
                </div>
                <div className="flex items-center justify-center gap-3 pt-2 flex-wrap">
                  {applyReceipt.applyUrl && (
                    <a
                      href={applyReceipt.applyUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="px-4 py-2 border border-blue-300 dark:border-blue-700 text-blue-600 dark:text-blue-400 rounded-xl text-xs font-bold flex items-center gap-1.5"
                    >
                      Open {applyReceipt.company} Portal <ExternalLink className="w-3.5 h-3.5" />
                    </a>
                  )}
                  <button
                    type="button"
                    onClick={() => {
                      setApplyModalJob(null);
                      setActiveTab('saved');
                    }}
                    className="px-5 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-xl text-xs font-extrabold"
                  >
                    View in Applied Tracker
                  </button>
                </div>
              </div>
            ) : (
              <form onSubmit={handleDirectApplySubmit} className="p-6 space-y-4 max-h-[80vh] overflow-y-auto">
                {applyError && (
                  <div className="bg-red-50 dark:bg-red-950/30 border border-red-200 dark:border-red-800 p-3 rounded-xl text-xs font-semibold text-red-700 dark:text-red-300">
                    {applyError}
                  </div>
                )}

                {/* Upload New Resume PDF */}
                <div className="space-y-2">
                  <label className="block text-xs font-extrabold text-gray-700 dark:text-gray-200">
                    Attach Resume (PDF) *
                  </label>
                  <label className="flex flex-col items-center justify-center border-2 border-dashed border-blue-300 dark:border-blue-700 rounded-xl p-4 bg-blue-50/40 dark:bg-blue-950/20 cursor-pointer hover:bg-blue-50 dark:hover:bg-blue-950/30 transition-colors">
                    <Upload className="w-5 h-5 text-blue-600 mb-1" />
                    <span className="text-xs font-bold text-gray-800 dark:text-gray-200">
                      {uploadFile ? `Selected: ${uploadFile.name}` : 'Click to upload a new PDF resume (max 10MB)'}
                    </span>
                    <span className="text-[10px] text-gray-500 mt-0.5">
                      {uploadFile ? `${(uploadFile.size / 1024).toFixed(1)} KB • Ready to submit & analyze` : 'Automatically saves to your Resume Analyzer profile too'}
                    </span>
                    <input
                      type="file"
                      accept=".pdf,application/pdf"
                      className="hidden"
                      onChange={(e) => {
                        const f = e.target.files?.[0];
                        if (f) setUploadFile(f);
                      }}
                    />
                  </label>

                  {resumes.length > 0 && (
                    <div className="pt-1">
                      <label className="block text-[11px] font-bold text-gray-500 mb-1">
                        Or choose an existing uploaded resume:
                      </label>
                      <select
                        value={uploadFile ? '' : selectedResumeId}
                        onChange={(e) => {
                          setUploadFile(null);
                          setSelectedResumeId(e.target.value);
                        }}
                        className="w-full px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900"
                      >
                        {resumes.map((r) => (
                          <option key={r.id} value={r.id}>
                            {r.fileName} {r.score ? `(ATS Score: ${r.score}/100)` : ''}
                          </option>
                        ))}
                      </select>
                    </div>
                  )}
                </div>

                {/* GitHub / Portfolio Link */}
                <div>
                  <label className="block text-xs font-extrabold text-gray-700 dark:text-gray-200 mb-1">
                    GitHub / Portfolio Link (Optional)
                  </label>
                  <input
                    type="url"
                    value={portfolioUrl}
                    onChange={(e) => setPortfolioUrl(e.target.value)}
                    placeholder="https://github.com/your-username"
                    className="w-full px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900 focus:ring-2 focus:ring-blue-500 focus:outline-none"
                  />
                </div>

                {/* Cover Note */}
                <div>
                  <label className="block text-xs font-extrabold text-gray-700 dark:text-gray-200 mb-1">
                    Quick Cover Note (Optional)
                  </label>
                  <textarea
                    rows={3}
                    value={coverNote}
                    onChange={(e) => setCoverNote(e.target.value)}
                    className="w-full px-3 py-2 text-xs border border-gray-300 dark:border-gray-600 rounded-xl bg-gray-50 dark:bg-gray-900 focus:ring-2 focus:ring-blue-500 focus:outline-none"
                  />
                </div>

                <div className="flex items-center justify-between gap-3 pt-2 border-t border-gray-100 dark:border-gray-700">
                  {applyModalJob.applyUrl ? (
                    <a
                      href={applyModalJob.applyUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="text-xs font-bold text-blue-600 hover:underline flex items-center gap-1"
                    >
                      Or apply on {applyModalJob.company} site <ExternalLink className="w-3 h-3" />
                    </a>
                  ) : <span />}
                  <div className="flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => setApplyModalJob(null)}
                      className="px-4 py-2 text-xs font-bold text-gray-600 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-xl"
                    >
                      Cancel
                    </button>
                    <button
                      type="submit"
                      disabled={applying}
                      className="px-5 py-2 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white text-xs font-extrabold rounded-xl flex items-center gap-1.5 shadow"
                    >
                      <Send className="w-3.5 h-3.5" />
                      {applying ? 'Submitting Application…' : 'Submit Application'}
                    </button>
                  </div>
                </div>
              </form>
            )}
          </div>
        </div>
      )}

    </div>
  );
}
