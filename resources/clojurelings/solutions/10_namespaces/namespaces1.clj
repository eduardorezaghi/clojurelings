(ns clojurelings.namespaces1
  (:require [clojure.set :refer [intersection union]]
            [clojure.string :as str]
            [clojure.test :refer [deftest is]]))

(defn slugify [s]
  (-> s str/trim str/lower-case (str/replace #"\s+" "-")))

(defn shared-and-all [a b]
  {:shared (intersection a b)
   :all (union a b)})

(deftest namespaces-require-test
  (is (= "hello-clojure-world" (slugify "  Hello   Clojure World ")))
  (is (= {:shared #{:b} :all #{:a :b :c}}
         (shared-and-all #{:a :b} #{:b :c}))))
