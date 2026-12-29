(ns clojurelings.solutions
  (:require [babashka.fs :as fs]
            [clojurelings.state :as state]))

(def solution-stub
  ";; DON'T EDIT THIS SOLUTION FILE!\n;; It will be automatically filled after you finish the exercise.\n")

(defn- copy-file!
  [src dst]
  (fs/create-dirs (fs/parent dst))
  (fs/copy src dst {:replace-existing true}))

(defn- write-stub!
  [dst]
  (fs/create-dirs (fs/parent dst))
  (spit (fs/file dst) solution-stub))

(defn reveal-solution!
  "Populate solutions/<dir>/<name>.clj from the reference solution template."
  [root exercise]
  (let [src (fs/file root (:template-solution exercise))
        dst (fs/file root (:solution-path exercise))]
    (when (fs/exists? src)
      (copy-file! src dst)
      (str (:solution-path exercise)))))

(defn read-solution
  "Return the reference solution string for an exercise."
  [root exercise]
  (let [src (fs/file root (:template-solution exercise))]
    (when (fs/exists? src)
      (slurp src))))

(defn reset-exercise!
  "Restore exercises/<dir>/<name>.clj from template and reset its solution stub."
  [root exercise]
  (let [src-ex (fs/file root (:template-exercise exercise))
        dst-ex (fs/file root (:path exercise))
        dst-sol (fs/file root (:solution-path exercise))]
    (when-not (fs/exists? src-ex)
      (throw (ex-info (str "Template not found: " src-ex) {:path (str src-ex)})))
    (copy-file! src-ex dst-ex)
    (write-stub! dst-sol)))

(defn init-workspace!
  "Ensure every exercise and solution stub exists without overwriting learner work
   (unless :force? true)."
  ([root exercises] (init-workspace! root exercises {}))
  ([root exercises {:keys [force?]}]
   (doseq [ex exercises]
     (let [src-ex (fs/file root (:template-exercise ex))
           dst-ex (fs/file root (:path ex))
           dst-sol (fs/file root (:solution-path ex))]
       (when (and (fs/exists? src-ex) (or force? (not (fs/exists? dst-ex))))
         (copy-file! src-ex dst-ex))
       (when (or force? (not (fs/exists? dst-sol)))
         (write-stub! dst-sol))))))

(defn reset-all!
  "Reset all exercises, solution stubs, and .clojurelings-state.txt."
  [root exercises]
  (init-workspace! root exercises {:force? true})
  (let [sf (state/state-file root)]
    (when (fs/exists? sf)
      (fs/delete sf)))
  (state/write-state! root (state/default-state exercises)))
